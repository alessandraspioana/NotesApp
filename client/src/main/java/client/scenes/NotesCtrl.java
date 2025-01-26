package client.scenes;


import client.services.MarkdownService;
import client.services.NoteService;
import client.services.TagService;
import client.utils.FileEntityServerUtils;
import client.utils.SynchronizationControl;
import client.utils.ServerUtils;
import commons.BasicNote;
import commons.FileEntity;
import jakarta.inject.Inject;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;

import javafx.scene.input.*;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.web.WebView;

import javafx.event.ActionEvent;

import javafx.stage.*;

import javafx.util.Duration;

import java.awt.event.ActionListener;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.prefs.Preferences;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;
import commons.Collection;
import org.springframework.data.jpa.repository.query.JSqlParserUtils;


/**
 * Controller class for the notes interface that manages text input, Markdown rendering,
 * and language localization.
 * This class handles:
 * - Text input via text area and title field
 * - Markdown rendering in a WebView
 * - Multi-language support with user language preferences
 * - Search functionality
 * - File attachment tracking
 * The controller maintains language preferences between sessions using the Preferences API
 * and supports dynamic language switching through a language selection menu.
 */
public class NotesCtrl {

    private final Map<String, String> supportedLanguages = new HashMap<>();
    private final SynchronizationControl synchronizationControl;
    private Preferences prefs = Preferences.userNodeForPackage(NotesCtrl.class);
    private static final String LANGUAGE_KEY = "app_language";
    private ResourceBundle bundle;
    private final TagService tagService;
    public boolean nosaving = false;
    private List<String> collections;
    private int currentCollectionIndex = 0;
    private List<Node> verticalNavigationNodes;
    private List<Node> horizontalNavigationNodes;
    private int highlightedIndex = -1;


    @FXML
    private TextField titleField;

    @FXML
    private TextArea contentArea;

    @FXML
    private TextField searchBar;

    @FXML
    private Button searchButton;

    @FXML
    private Button undoButton;

    /**
     * The {@link WebView used for displaying the rendered HTML version of the Markdown.
     */
    @FXML
    WebView webView; // Rendered Markdown view


    @FXML
    private MenuButton languageButton;

    @FXML
    private Button themeButton;

    @FXML
    private ComboBox<String> changeCollectionCombobox;




    /**
     * The {@link MarkdownService} used to convert Markdown text to HTML.
     */
    private final MarkdownService markdownService;

    @FXML
    private Button showErrorsButton;

    @FXML
    private Label addedFilesLabel;

    @FXML
    TextArea errorBox;

    public BasicNote currentNote;

    public Collection currentCollection;

    @FXML
    public ListView<BasicNote> notesList;

    /**
     * The button used to trigger the 'Create Note' pop-up
     */
    @FXML
    private Button newNote;

    @FXML
    private Button addMedia;

    @FXML
    private ListView mediaBox;

    @FXML
    private Button deleteNote;

    @FXML
    private ComboBox<String> collectionsComboBox;

    @FXML
    private ListView<Collection> collectionsList;

    /**
     * The button used to choose which tag.
     */
    @FXML
    private ComboBox tagFilter;

    /**
     * The label for filtering by tags.
     */
    @FXML
    private Label tagFilterLabel;

    /**
     * The button used to clear tags./
     */
    @FXML
    private Button clearTagsButton;

    @FXML
    public Label informationalPopupMessage;

    @FXML
    public Pane informationalPopup;

    @FXML
    public Label errorPopupMessage;

    @FXML
    public Pane errorPopup;

    public boolean closeButtonPressed = false;

    @FXML
    private MenuButton tagFilterMenu; // Replace ComboBox with MenuButton

    /**
     * The array list storing past states of the current note for undo
     */
    @Inject
    ArrayList<BasicNote> undoList;

    private boolean undoForbiddenDelete = false;

    /**
     * Timestamp of last time the Crtl-Z bind was used (to make it controllable not instantly undoing everything)
     */
    private long lastUndoTime = 0;

    /**
     * the note service we'll use to communicate with our server
     */
    private final NoteService noteService;


    /**
     * Constructs a new {@code NotesCtrl} with the given {@link MarkdownService}.
     * Initializes the Markdown rendering service.
     * Sets up the server communication service.
     * Configures the supported languages including: English, Dutch, German, Polish
     *
     * @param markdownService the service responsible for converting Markdown text to HTML (found in client/services folder).
     * @param noteService the service for communicating with our server
     * @param tagService the service responsible for handling note tags
     * @param synchronizationControl real-time synchronization
     */
    @Inject
    public NotesCtrl(MarkdownService markdownService, NoteService noteService, TagService tagService, SynchronizationControl synchronizationControl) {
        this.markdownService = markdownService;
        this.noteService = noteService;
        this.tagService = tagService;
        this.synchronizationControl = synchronizationControl;
        supportedLanguages.put("en", "English");
        supportedLanguages.put("nl", "Nederlands");
        supportedLanguages.put("de", "Deutsch");
        supportedLanguages.put("pl", "Polski");
    }

    @Inject
    FileEntityServerUtils fileEntityServerUtils;

    @Inject
    ServerUtils serverUtils;

    // Add a field to track whether any popup is currently visible
    private boolean popupShown = false;
    private PauseTransition activeDelay;

    /**
     * Displays an error popup message that slides into view from the bottom of the screen.
     *
     * This method sets the message to be displayed in the error popup and uses a `Timeline` animation to slide the popup into
     * view from below the screen (starting at a `translateY` of 80). If another popup is already being displayed, it will
     * cancel the ongoing delay and immediately close the existing popup to ensure only one popup is visible at a time.
     *
     * The popup will remain visible for 3 seconds by default and then automatically slide out of view unless manually
     * closed by the user.
     *
     * @param message The message to be displayed in the error popup.
     */
    public void showErrorPopup(String message) {
        errorPopupMessage.setText(message);

        synchronized (this) {
            // If any popup is already shown, immediately cancel the delay and close it
            if (popupShown) {
                if (activeDelay != null) {
                    activeDelay.stop(); // Stop the active delay
                }
                hideErrorPopup(false); // Close without animation for seamless transition
                hideInformationPopup(false);
            }

            popupShown = true;

            // Create the slide-in animation for the popup
            Timeline slideIn = new Timeline(
                    new KeyFrame(Duration.ZERO, new KeyValue(errorPopup.translateYProperty(), 80)),
                    new KeyFrame(Duration.seconds(0.3), new KeyValue(errorPopup.translateYProperty(), 0))
            );

            // Set a delay after the popup has fully appeared, then hide it after 3 seconds
            slideIn.setOnFinished(event -> {
                activeDelay = new PauseTransition(Duration.seconds(3)); // Assign the new delay
                activeDelay.setOnFinished(e -> {
                    if (!closeButtonPressed) {
                        hideErrorPopup(true); // Hide with animation
                    }
                });
                activeDelay.play();
            });

            slideIn.play();
        }
    }

    private static int themeParity = 1;

    private Scene scene;

    public void setScene(Scene scene) {
        this.scene = scene;
    }

    @FXML
    private void changeTheme() {
        if(themeParity == 1) {
            scene.getStylesheets().clear();
            String css = this.getClass().getResource("Application.css").toExternalForm();
            scene.getStylesheets().add(css);
            System.out.println("Theme changed to original");

        }
        else {
            scene.getStylesheets().clear();
            String css = this.getClass().getResource("Contrast.css").toExternalForm();
            scene.getStylesheets().add(css);
            System.out.println("Theme changed to contrast");
        }
        themeParity *= -1;
    }

    /**
     * Hides the error popup by sliding it out of view.
     *
     * This method uses a `Timeline` animation to slide the popup out of view by changing the `translateY` property from
     * 0 to 80. It optionally skips the animation for an immediate close. Once the popup is hidden, the `popupShown` flag
     * is reset, allowing subsequent popups to be displayed.
     *
     * @param withAnimation A boolean indicating whether to hide the popup with a slide-out animation. If `false`, the popup
     *                      will close immediately without any animation.
     */
    public void hideErrorPopup(Boolean withAnimation) {
        if (withAnimation) {
            // Create the slide-out animation for the popup
            Timeline slideOut = new Timeline(
                    new KeyFrame(Duration.ZERO, new KeyValue(errorPopup.translateYProperty(), 0)),
                    new KeyFrame(Duration.seconds(0.3), new KeyValue(errorPopup.translateYProperty(), 250))
            );

            slideOut.setOnFinished(event -> popupShown = false); // Reset the popupShown state when animation finishes
            slideOut.play();
        } else {
            // Immediately reset the popup position and state without animation
            errorPopup.setTranslateY(250);
            popupShown = false;
        }
    }

    public void setTextArea(String noteContent) {
        contentArea.setText(noteContent);
        Platform.runLater(() -> updatePreview(noteContent));
    }

    public BasicNote getCurrentNote() {
        return currentNote;
    }

    /**
     * Displays an informational popup message that slides into view from the bottom of the screen.
     *
     * This method sets the message to be displayed in the informational popup and uses a `Timeline` animation to slide the
     * popup into view from below the screen (starting at a `translateY` of 80). If another popup is already being displayed,
     * it will cancel the ongoing delay and immediately close the existing popup for seamless transitions.
     *
     * The popup will remain visible for 3 seconds by default and then automatically slide out of view unless manually
     * closed by the user.
     *
     * @param message The message to be displayed in the informational popup.
     */
    public void showInformationPopup(String message) {
        informationalPopupMessage.setText(message);

        synchronized (this) {
            // If any popup is already shown, immediately cancel the delay and close it
            if (popupShown) {
                if (activeDelay != null) {
                    activeDelay.stop(); // Stop the active delay
                }
                hideInformationPopup(false); // Close without animation for seamless transition
                hideErrorPopup(false);
            }

            popupShown = true;

            // Create the slide-in animation for the popup
            Timeline slideIn = new Timeline(
                    new KeyFrame(Duration.ZERO, new KeyValue(informationalPopup.translateYProperty(), 80)),
                    new KeyFrame(Duration.seconds(0.3), new KeyValue(informationalPopup.translateYProperty(), 0))
            );

            // Set a delay after the popup has fully appeared, then hide it after 3 seconds
            slideIn.setOnFinished(event -> {
                activeDelay = new PauseTransition(Duration.seconds(3)); // Assign the new delay
                activeDelay.setOnFinished(e -> {
                    if (!closeButtonPressed) {
                        hideInformationPopup(true); // Hide with animation
                    }
                });
                activeDelay.play();
            });

            slideIn.play();
        }
    }

    /**
     * Hides the informational popup by sliding it out of view.
     *
     * This method creates a `Timeline` animation to slide the informational popup out of view by changing the `translateY`
     * property from 0 to 80. It can optionally close the popup immediately without animation. Once the popup is hidden, the
     * `popupShown` flag is reset, enabling future popups to be displayed.
     *
     * @param withAnimation A boolean indicating whether to hide the popup with a slide-out animation. If `false`, the popup
     *                      will close immediately without any animation.
     */
    public void hideInformationPopup(boolean withAnimation) {
        if (withAnimation) {
            // Create the slide-out animation for the popup
            Timeline slideOut = new Timeline(
                    new KeyFrame(Duration.ZERO, new KeyValue(informationalPopup.translateYProperty(), 0)),
                    new KeyFrame(Duration.seconds(0.3), new KeyValue(informationalPopup.translateYProperty(), 250))
            );

            slideOut.setOnFinished(event -> popupShown = false); // Reset the popupShown state when animation finishes
            slideOut.play();
        } else {
            // Immediately reset the popup position and state without animation
            informationalPopup.setTranslateY(250);
            popupShown = false;
        }
    }

    /**
     * Manually closes the error popup when the close button is clicked.
     *
     * This method marks the popup as manually closed using the `closeButtonPressed` flag, which prevents the automatic
     * closing animation from triggering. The popup is then hidden immediately without animation.
     */
    public void closeErrorPopup() {
        closeButtonPressed = true;  // Mark the popup as manually closed by the user
        hideErrorPopup(false);    // Hide the popup immediately
        hideInformationPopup(false);

    }

    /**
     * Manually closes the informational popup when the close button is clicked.
     *
     * This method marks the popup as manually closed using the `closeButtonPressed` flag, which prevents the automatic
     * closing animation from triggering. The popup is then hidden immediately without animation.
     */
    public void closeInfoPopup() {
        closeButtonPressed = true;  // Mark the popup as manually closed by the user
        hideInformationPopup(false);    // Hide the popup immediately
        hideErrorPopup(false);
    }

    /***
     * Initializes the controller by setting up a listener for the {@link TextArea} and rendering
     * an initial empty state in the {@link WebView}.
     */
    public void initialize() throws Exception {

        populateSelectTagsMenu();

        // Add a listener for tag selection
        tagFilterMenu.setOnAction(event -> onTagSelected());
        // Error box can't be edited

        Platform.runLater(() -> {
            initializeLanguageSupport();
        });

        if (noteService.getDefaultCollection() == null) {
            Collection newCollection = new Collection();
            newCollection.setTitle("collection");
            newCollection.setNotes(new ArrayList<>());
            newCollection = noteService.createCollection(newCollection);
            newCollection = noteService.setDefaultCollection(newCollection);
            this.addCollectionToComboBox(newCollection);
        }

//        // Error box can't be edited this way
//        errorBox.setEditable(false);

        // Add a KeyEvent filter to capture global key presses
        fetchCollections();
        Platform.runLater(() -> {
            Scene scene = searchBar.getScene();
            if (scene != null) {
                scene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyboardShortcuts);
            } else {
                System.err.println("Scene is not attached to searchBar.");
            }
        });

        // Initialize vertical and horizontal navigation nodes
        verticalNavigationNodes = List.of(searchBar, collectionsComboBox
                , notesList, newNote, deleteNote, addMedia, titleField, contentArea);
        horizontalNavigationNodes = List.of(newNote, deleteNote);


        // Add key event handler for navigation
        Platform.runLater(() -> {
            Scene scene = searchBar.getScene();
            if (scene != null) {
                scene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyboardNavigation);
            } else {
                System.err.println("Scene is not attached to the searchBar.");
            }
        });

        setupCollectionsComboBoxNavigation();

        setupContextMenu();

        // Set up debounce logic for saving
        Timeline debounceSave = new Timeline(new KeyFrame(Duration.millis(500), event -> saveNote()));
        debounceSave.setCycleCount(1);

        // Add listeners for auto-save
        contentArea.textProperty().addListener((observable, oldValue, newValue) -> {
            if (currentNote != null) {
            currentNote.setContent(newValue);
                synchronizationControl.sendNote(currentNote);
            if (currentNote != null && !nosaving) {
            currentNote.setContent(newValue);
                updatePreview(newValue); // Update Markdown preview
                debounceSave.playFromStart(); // Trigger auto-save
            }
        }
        });




        contentArea.setOnKeyTyped(a -> {
            if (contentArea.isEditable()) {
                synchronizationControl.sendNote(currentNote);


            }});



        // Variable to store the initial value when the field is first selected
        String[] initialFocusValue = {null};


        // Listener to detect when the field is focused and store the initial value
        titleField.focusedProperty().addListener((observable, oldValue, isFocused) -> {
            if (isFocused) {
                // Store the current value when the field gains focus
                initialFocusValue[0] = titleField.getText();
            } else {


                boolean isDuplicate = notesList.getItems().stream()
                        .anyMatch(note -> note != currentNote && note.getTitle().equalsIgnoreCase(titleField.getText().trim()));
                // Reset the field to the initial value if it's empty when focus is lost
                if (titleField.getText() == null || titleField.getText().trim().isEmpty() || isDuplicate) {
                    titleField.setText(initialFocusValue[0]);
                }else if (!titleField.getText().equals(initialFocusValue[0])) {
                    // Show the popup if the value has changed
                    showInformationPopup("Info: Note's title changed successfully!");
                }
                // Refresh the ListView after focus is lost
                notesList.refresh();
            }
        });


        // Listener for text changes to handle valid updates
        titleField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (currentNote != null) {
                boolean isDuplicate = notesList.getItems().stream()
                        .anyMatch(note -> note != currentNote && note.getTitle().equalsIgnoreCase(newValue.trim()));
                if (newValue != null && !newValue.trim().isEmpty() && !isDuplicate) {
                    // Update the note's title and save
                    currentNote.setTitle(newValue);
                    saveNote(); // Save immediately
                }
            }
        });


        // Add listener for pressing the "Enter" key to lose focus
        titleField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                // When "Enter" is pressed, lose focus from the titleField
                titleField.getParent().requestFocus();
                if(!titleField.getText().equals(initialFocusValue[0])){
                    showInformationPopup("Info: Note's title changed successfully!");
                }
            }
        });


        // Set up event for clicking "Clear Tags"
        clearTagsButton.setOnAction(event -> clearTags());

        // Initialize Tags filter
        try {
            List<String> allTags = new ArrayList<>(noteService.getAllTags());
            Collections.sort(allTags);

            // Set up event when choosing a tag
            for(String tag : allTags) {
                CheckBox checkBox = new CheckBox(tag);
                checkBox.setOnAction(event -> filterNotesByTags());
                tagFilter.getItems().add(checkBox);
            }
        } catch (Exception e) {
            showErrorPopup(bundle.getString("popup.errorLoadingTag"));
        }

        // Add a listener to the webview
        webView.getEngine().setOnAlert(event -> {
            handleLinkClick(event.getData());
        });

        // Initialize currentNote based on selected item in the ListView
        currentNote = notesList.getSelectionModel().getSelectedItem();

        // Add a listener to update currentNote when selection changes
        notesList.getSelectionModel().selectedItemProperty().addListener((observable, oldSelection, newSelection) -> {
            if (currentNote != null) {
                this.saveNote();
            }
            currentNote = newSelection;
            if (currentNote != null) {
                titleField.setText(currentNote.getTitle()); // Populate the title
                contentArea.setText(currentNote.getContent()); // Populate the content
                contentArea.setEditable(true);
                titleField.setEditable(true);

                //
                showMedia(currentNote);

                // Update the Markdown preview
                updatePreview(currentNote.getContent());

                changeCollectionCombobox.setValue(null);
                loadNotesCollectionChangeCombobox();
                if (oldSelection != null && oldSelection.getID() != newSelection.getID()) {
                    undoList.clear();
                    undoForbiddenDelete = false;
                }
            } else {
                titleField.clear();
                contentArea.clear();
                contentArea.setEditable(false);
                titleField.setEditable(false);
                changeCollectionCombobox.setValue(null);
                webView.getEngine().loadContent("");
            }

        });

        // If no note is selected initially, render empty state
        if (currentNote == null) {
            titleField.setText("");
            contentArea.setText("Select or add a note to get started");
            contentArea.setEditable(false);
            titleField.setEditable(false);
            webView.getEngine().loadContent("");
        }

        // Enable drag-and-drop functionality for reordering notes in the ListView
        notesList.setCellFactory(param -> {
            ListCell<BasicNote> cell = new ListCell<BasicNote>() {
                @Override
                protected void updateItem(BasicNote item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty ? null : item.getTitle());

                    if (isSelected()) {
                        setTextFill(Color.WHITE); // White text for selected items
                        setStyle("-fx-background-color: #606060;"); // Optional: set background color for selection
                    } else {
                        setTextFill(Color.BLACK); // Default text color
                        setStyle("-fx-background-color: transparent;"); // Reset background
                    }
                }
            };

            // Drag and drop logic (unchanged)
            cell.setOnDragDetected(event -> {
                if (!cell.isEmpty()) {
                    Dragboard db = cell.startDragAndDrop(TransferMode.MOVE);
                    ClipboardContent content = new ClipboardContent();
                    content.putString(cell.getItem().toString());
                    db.setContent(content);
                    event.consume();
                }
            });

            cell.setOnDragOver(event -> {
                if (event.getGestureSource() != cell && event.getDragboard().hasString()) {
                    event.acceptTransferModes(TransferMode.MOVE);
                }
                event.consume();
            });

            cell.setOnDragDropped(event -> {
                Dragboard db = event.getDragboard();
                if (db.hasString()) {
                    String draggedItem = db.getString();
                    int draggedIndex = 0;
                    for (int i = 0; i < notesList.getItems().size(); i++) {
                        if (notesList.getItems().get(i).getTitle().equals(draggedItem)) {
                            draggedIndex = i;
                            break;
                        }
                    }
                    int targetIndex = notesList.getItems().indexOf(cell.getItem());

                    if (draggedIndex != targetIndex && targetIndex != -1) {
                        Collections.swap(notesList.getItems(), draggedIndex, targetIndex);
                    }
                }
                event.setDropCompleted(true);
                event.consume();
            });

            return cell;
        });

        /* Set initial combobox values*/

        //Populate the combobox with the existing collections
        loadCollectionsToComboBox();

        // Load notes from the service
        loadNotesToList();

        // Listener to save the selected combobox item when the user changes it
        collectionsComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                saveSelectedCollection(newValue);  // Save selected collection
                loadNotesToList();
            }
        });

        changeCollectionCombobox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && oldValue != null && !newValue.equals(oldValue)) {
                changeSelectedNotesCollection(newValue);
            }
        });

        for(BasicNote note : noteService.getAllNotes() ){
            System.out.println(note.getIdOfCollection());
        }

        //FileEntity show options on right click.
        setupMediaContextMenu();

        tagService.updateGlobalTags(noteService.getAllNotes());

        // Populate the tags menu
        populateSelectTagsMenu();

        tagFilterMenu.setOnAction(event -> onTagSelected());


        // Initialize Tags filter
        try {
            List<String> allTags = new ArrayList<>(noteService.getAllTags());
            Collections.sort(allTags);

            // Set up event when choosing a tag
            for (String tag : allTags) {
                CheckBox checkBox = new CheckBox(tag);
                checkBox.setOnAction(event -> filterNotesByTags());

                // Wrap the CheckBox in a CustomMenuItem
                CustomMenuItem menuItem = new CustomMenuItem(checkBox);
                menuItem.setHideOnClick(false); // Prevent menu from closing on click
                tagFilterMenu.getItems().add(menuItem); // Add the CustomMenuItem to the MenuButton
            }
        } catch (Exception e) {
            showErrorPopup("Failed to load tags: " + e.getMessage());
        }

        try {
            List<BasicNote> allNotes = noteService.getAllNotes();
            for (BasicNote note : allNotes) {
                tagService.updateTagsForNoteContent(note); // Ensures all notes have up-to-date tags
            }
        } catch (Exception e) {
            showErrorPopup("Failed to initialize tags for notes: " + e.getMessage());
        }

        undoButton.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene != null) {
                KeyCombination undoKC = new KeyCodeCombination(KeyCode.Z, KeyCombination.SHORTCUT_DOWN);
                undoButton.getScene().addMnemonic(new Mnemonic(undoButton, undoKC));
            }
        });
        contentArea.addEventFilter(KeyEvent.ANY, event -> {
            KeyCombination undoKC = new KeyCodeCombination(KeyCode.Z, KeyCombination.SHORTCUT_DOWN);
            KeyCombination redoKC = new KeyCodeCombination(KeyCode.Y, KeyCombination.SHORTCUT_DOWN);
            if (undoKC.match(event) || redoKC.match(event)) {
                undo();
                event.consume();
            }
        });

        loadNotesToList();

        undoList.clear();
        undoForbiddenDelete = false;
    }


    /**
     * Loads notes into the list view based on the selected collection from the ComboBox.
     * If "All" is selected, all notes are displayed. Otherwise, only notes belonging
     * to the selected collection are shown. Automatically selects the first note if available.
     */
    public void loadNotesToList() {

        try {
            List<BasicNote> allNotes = noteService.getAllNotes();

            // Ensure tags are updated for each note
            for (BasicNote note : allNotes) {
                tagService.updateTagsForNoteContent(note);
            }

            // Populate notes list
            notesList.getItems().setAll(allNotes);
        } catch (Exception e) {
            showErrorPopup("Failed to load notes: " + e.getMessage());
        }

        try {
            // Fetch all notes
            List<BasicNote> allNotes = noteService.getAllNotes();

            // Determine which notes to load based on the selected collection
            List<BasicNote> filteredNotes = (getCollectionFromCombobox() == null)
                    ? allNotes // Show all notes if no specific collection is selected
                    : allNotes.stream()
                    .filter(note -> note.getIdOfCollection().equals(getCollectionFromCombobox().getID()))
                    .collect(Collectors.toList());

            if (getCollectionFromCombobox() == null) {
                synchronizationControl.subscribeToEverything();
            } else {
                synchronizationControl.subscribeToNotesCollection(new BasicNote("", getCollectionFromCombobox().getID()));
            }

            // Populate the list view
            notesList.getItems().setAll(filteredNotes);

            // Automatically select the first note if the list is not empty
            if (!notesList.getItems().isEmpty()) {
                notesList.getSelectionModel().selectFirst();
            }
        } catch (Exception e) {
            // Display an error popup if notes cannot be loaded
            showErrorPopup(bundle.getString("popup.errorLoadingNotesFromServer"));
        }
    }

    @FXML
    public void reloadNotes() {
        loadCollectionsToComboBox();
        tagFilterMenu.getItems().clear();
        populateSelectTagsMenu();
        clearTags();
        loadNotesToList();
        rerender();
    }

    // Method for clearing Tags
@FXML
public void clearTags() {
    // Uncheck all CheckBoxes in the tagFilterMenu
    for (MenuItem item : tagFilterMenu.getItems()) {
        if (item instanceof CustomMenuItem menuItem) {
            Node content = menuItem.getContent();
            if (content instanceof CheckBox checkBox) {
                checkBox.setSelected(false);
            }
        }
    }

    // Show all notes
    try {
        loadNotesToList();
    } catch (Exception e) {
        showErrorPopup("Failed to clear tags and reload notes: " + e.getMessage());
    }
}



    public void filterNotesByTags() {
        try {
            // Collect selected tags
            List<String> selectedTags = new ArrayList<>();
            for (MenuItem item : tagFilterMenu.getItems()) {
                if (item instanceof CustomMenuItem menuItem) {
                    Node content = menuItem.getContent();
                    if (content instanceof CheckBox checkBox && checkBox.isSelected()) {
                        selectedTags.add(checkBox.getText());
                    }
                }
            }

            System.out.println("Selected tags: " + selectedTags);

            // If no tags are selected, show all notes
            if (selectedTags.isEmpty()) {
                loadNotesToList();
                return;
            }

            // Filter notes containing all selected tags
            List<BasicNote> filteredNotes = noteService.getAllNotes().stream()
                    .filter(note -> {
                        System.out.println("Note: " + note.getTitle() + ", Tags: " + note.getTags());
                        return note.getTags().containsAll(selectedTags);
                    })
                    .collect(Collectors.toList());

            System.out.println("Filtered notes: " + filteredNotes);

            // Update the notesList with the filtered notes
            notesList.getItems().clear();
            notesList.getItems().addAll(filteredNotes);

        } catch (Exception e) {
            showErrorPopup(bundle.getString("popup.errorFilterNotesByTags") + e.getMessage());
        }
    }




    void handleLinkClick(String data) {
        if (data.startsWith("tag:")){
            String tag = data.substring(4); // extract tag name
            for (Object item : tagFilterMenu.getItems()) {
                if (item instanceof CheckBox checkBox && checkBox.getText().equals(tag)) {
                    checkBox.setSelected(true); // select the tag
                    break;
                }
            }

            // manually trigger filtering
            filterNotesByTags();

        }else if (data.startsWith("note:")){
            String noteTitle = data.substring(5); // extract note title
            switchToNoteByTitle(noteTitle);
        }
    }

    // switch to selected note by title
    void switchToNoteByTitle(String title) {
        try{
            for (BasicNote note : notesList.getItems()) {
                if (note.getTitle().equalsIgnoreCase(title)) {
                    notesList.getSelectionModel().select(note);
                    loadNote(note);
                    return;
                }
            }
            showErrorPopup(bundle.getString("popup.errorNoteByTitle") + title);
        } catch (Exception e) {
            showErrorPopup(bundle.getString("popup.errorSwitchNote"));
        }
    }

    private void searchByTag(String tag) {
        try {
            notesList.getItems().clear();
            notesList.getItems().addAll(noteService.searchNotes("#" + tag));
        } catch (Exception e) {
            showErrorPopup(bundle.getString("popup.errorSearchNotes") + e.getMessage());
        }
    }

    private void switchToNote(String noteTitle) {
        try{
            for(BasicNote note : notesList.getItems()) {
                if (note.getTitle().equals(noteTitle)) {
                    notesList.getSelectionModel().select(note);
                    loadNote(note);
                    return;
                }
            }
            showErrorPopup(bundle.getString("popup.errorTitleNotFound1") + noteTitle + bundle.getString("popup.errorTitleNotFound2"));
        } catch (Exception e) {
            showErrorPopup(bundle.getString("popup.errorLoadingNote"));
        }

    }

    /**
     * Initializes language support by loading the saved language preference
     * and setting up the language selection menu.
     * This method applies the saved language to the UI
     * and retrieves the saved language code from system preferences.
     */
    private void initializeLanguageSupport() {
        String savedLanguage = prefs.get(LANGUAGE_KEY, "en");
        System.out.println("Loaded saved language: " + savedLanguage);

        setupLanguageMenu();
        setLanguage(savedLanguage);
    }

    /**
     * Sets up the language selection menu with supported languages and their flags.
     * Creates a menu item for each supported language
     * with the corresponding flag icon.
     * Handles missing flag elements with try-catch blocks.
     */
    private void setupLanguageMenu() {
        supportedLanguages.forEach((code, name) -> {
            MenuItem item = new MenuItem(name);
            try {
                String imagePath = "/client/scenes/flags/" + code + ".png";
                Image flagImage = new Image(getClass().getResourceAsStream(imagePath));
                if(flagImage.isError()) {
                    System.err.println("Error loading flag image for " + code);
                }
                ImageView flag = new ImageView(flagImage);
                flag.setFitHeight(16);
                flag.setFitWidth(24);
                item.setGraphic(flag);
                item.setOnAction(event -> setLanguage(code));
                languageButton.getItems().add(item);
            } catch (Exception e) {
                System.err.println("Could not load flag for " + code + ": " + e.getMessage());
                item.setOnAction(event -> setLanguage(code));
                languageButton.getItems().add(item);
            }

        });

        try {
            String currentLang = prefs.get(LANGUAGE_KEY, "en");
            String imagePath = "/client/scenes/flags/" + currentLang + ".png";
            Image flagImage = new Image(getClass().getResourceAsStream(imagePath));
            ImageView currentFlag = new ImageView(flagImage);
            currentFlag.setFitHeight(16);
            currentFlag.setFitWidth(24);
            languageButton.setGraphic(currentFlag);
        } catch (Exception e) {
            System.err.println("Could not load initial flag: " + e.getMessage());
        }
    }

    /**
     * Changes the application's current language and updates
     * the UI elements accordingly.
     * Saves the selected language preference.
     * Loads the resource bundle for the new language.
     * Updates the language button's flag icon
     * @param languageCode the ISO (International Organization for Standardization)
     *                     language code to switch to
     */
    private void setLanguage(String  languageCode) {
        prefs.put(LANGUAGE_KEY, languageCode);

        Locale locale = new Locale(languageCode);
        bundle = ResourceBundle.getBundle("client.scenes.lang.strings", locale);

        ImageView flag = new ImageView(new Image(getClass().getResourceAsStream("/client/scenes/flags/" + languageCode + ".png")));
        flag.setFitHeight(16);
        flag.setFitWidth(24);
        languageButton.setGraphic(flag);

        updateUILanguage();
    }

    /**
     * Updates all UI elements with translated text from
     * the current language bundle.
     */
    private void updateUILanguage() {
        if(searchBar.getScene() != null) {
        searchButton.setText(bundle.getString("button.search"));
        searchBar.setPromptText(bundle.getString("search.placeholder"));
        tagFilter.setPromptText(bundle.getString("tagFilter.placeholder"));
        clearTagsButton.setText(bundle.getString("button.clearTags"));
        tagFilterLabel.setText(bundle.getString("label.filterTags"));
        showErrorsButton.setText(bundle.getString("button.showErrors"));
        addedFilesLabel.setText(bundle.getString("label.addedFiles"));


//        errorPopupMessage.setText(bundle.getString("label.errorPopup"));
//        informationalPopupMessage.setText(bundle.getString("label.infoPopup"));
//        showErrorsButton.setText(bundle.getString("button.showErrors"));

        Button searchButton = (Button) searchBar.getScene().lookup("#searchButton");
            if (searchButton != null) {
            searchButton.setText(bundle.getString("button.search"));
        }

            if (currentNote == null) {
            contentArea.setText(bundle.getString("textArea.placeholder"));
            }
        }
    }

    private void setupContextMenu() {
        notesList.setOnMousePressed(event -> {
            if (event.isSecondaryButtonDown() && notesList.getSelectionModel().getSelectedItem() != null) {
                ContextMenu contextMenu = new ContextMenu();
                MenuItem renameItem = new MenuItem("Rename Note");

                renameItem.setOnAction(e -> renameSelectedNote());

                contextMenu.getItems().add(renameItem);
                contextMenu.show(notesList, event.getScreenX(), event.getScreenY());
            }
        });
    }

    @FXML
    private void renameSelectedNote() {
        try {
            String oldTitle = currentNote.getTitle();

            // Load the FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("RenameNote.fxml"));
            Parent root = loader.load();

            // Get the selected note
            if (currentNote == null)
                return;

            // Set up the stage
            this.nosaving = true;
            Stage stage = new Stage();
            stage.setTitle("Rename Note");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL); // Blocks other windows until this one is closed

            // Initialize the controller with the note, stage, and full list of notes
            RenameNote controller = loader.getController();
            controller.initialize(currentNote, stage, notesList.getItems());


            // Show the stage
            stage.showAndWait();

            // Refresh the list to reflect the updated name
            notesList.refresh();
            currentNote.setTitle(currentNote.getTitle());
            titleField.setText(currentNote.getTitle());

            String newTitle = currentNote.getTitle();

            currentNote.setTitle(oldTitle);
            List<FileEntity> files = fileEntityServerUtils.getFilesFromNote(currentNote);
            currentNote.setTitle(newTitle);
            for(FileEntity fileEntity : files) {
                String trimmedName = URLEncoder.encode(fileEntity.getName(), StandardCharsets.UTF_8).replaceAll("\\+", "%20");

                String filePathThing = "";

                if(fileEntity.getType().contains("image")) {
                    filePathThing += "!";
                }

                filePathThing += "[" + fileEntity.getName() + "](" +
                        fileEntityServerUtils.getServerAddress() +
                        "api/files/" + currentNote.id + URLEncoder.encode(oldTitle, StandardCharsets.UTF_8).replaceAll("\\+", "%20") + "/data/" +
                        trimmedName + ")\n";

                String newFilePathThing = "";

                if(fileEntity.getType().contains("image")) {
                    newFilePathThing += "!";
                }

                newFilePathThing += "[" + fileEntity.getName() + "](" +
                        fileEntityServerUtils.getServerAddress() +
                        "api/files/" + currentNote.id + URLEncoder.encode(newTitle, StandardCharsets.UTF_8).replaceAll("\\+", "%20") + "/data/" +
                        trimmedName + ")\n";

                String editorResult = this.currentNote.getContent().replace(filePathThing, newFilePathThing);

                contentArea.setText(editorResult);

                this.currentNote.setContent(contentArea.getText());

                updatePreview(currentNote.getContent());
                this.contentArea.setText(currentNote.getContent());

                // Update the header titleField to reflect the renamed note
                titleField.setText(currentNote.getTitle());
                this.nosaving = false;
                this.saveNote();

                showMedia(this.currentNote);
            }
            showInformationPopup("info: Note title saved successfully!");

        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String convertTagsAndReferences(String markdownText) {
        if (markdownText == null) {
            return "";
        }

        //replace #tags with hyperlinks
        String htmlText = markdownText.replaceAll("#(\\w+)",
                "<a href='tag:$1'>#$1</a>");

        //replace [[references]] with hyperlinks
        htmlText = htmlText.replaceAll("\\[\\[(.*?)\\]\\]",
                "<a href='note:$1'>[$1]</a>");

        return htmlText;
    }

    /**
     * Updates the {@link WebView} with the HTML-rendered version of the provided Markdown text.
     * @param markdownText the Markdown text to be rendered as HTML.
     */
    public void updatePreview(String markdownText) {
        if (currentNote == null) {
            return;
        }

        try {
            Pattern pattern = Pattern.compile("!\\[(.+)]\\[(.+)]");
            Matcher matcher = pattern.matcher(markdownText);
            String encodedTitle = currentNote.id+URLEncoder.encode(currentNote.getTitle(), StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            while (matcher.find()) {
                String encodedFilename = URLEncoder.encode(matcher.group(2), StandardCharsets.UTF_8).replaceAll("\\+", "%20");
                String replacementStr = "!["+matcher.group(1)+"]("+
                        this.fileEntityServerUtils.getServerAddress()+"api/files/"+encodedTitle+"/data/"+encodedFilename+")";
                markdownText = markdownText.substring(0, matcher.start())+replacementStr+markdownText.substring(matcher.end(), markdownText.length());
                matcher = pattern.matcher(markdownText);
            }

            String renderedHtml = markdownService.renderMarkdown(markdownText);

            // Enhance the rendered HTML with tags and references as hyperlinks
            String enhancedHtml = convertTagsAndReferences(renderedHtml);

            // Load the enhanced HTML into the webview
            webView.getEngine().loadContent(enhancedHtml);

            noteService.updateTagsAndReferences(currentNote);

        } catch (Exception e) {
            webView.getEngine().loadContent("<p>Error rendering Markdown: " + e.getMessage() + "</p>");
        }
    }

    public void refreshNotesList() {
        try {
            // Clear the current list
            notesList.getItems().clear();

            // Fetch the updated notes from the server
            List<BasicNote> updatedNotes = noteService.getAllNotes();

            // Update the ListView with the fetched notes
            notesList.getItems().addAll(updatedNotes);

            // Automatically select the first note if available
            if (!updatedNotes.isEmpty()) {
                notesList.getSelectionModel().selectFirst();
                currentNote = notesList.getSelectionModel().getSelectedItem();

                // Update the Markdown preview for the first note
                if (currentNote != null) {
                    updatePreview(currentNote.getContent());
                }
            } else {
                // Clear the fields if no notes are present
                currentNote = null;
                titleField.clear();
                contentArea.clear();
                contentArea.setEditable(false);
                titleField.setEditable(false);
                changeCollectionCombobox.setValue(null);
                webView.getEngine().loadContent("");
            }
        } catch (Exception e) {
            // Show an error popup in case of failure
            showErrorPopup(bundle.getString("popup.errorRefreshNotesList"));
        }
    }

    @FXML
    void search(ActionEvent event) {
        String query = searchBar.getText();
        if(query.equals(" ")){
            query = "";
        }
        try {
            List<BasicNote> results = noteService.searchNotes(query);
            notesList.getItems().clear();
            notesList.getItems().addAll(results); // Display search results
            if(results.isEmpty()){
                showErrorPopup(bundle.getString("popup.errorNoteEmpty"));
            }
        } catch (Exception e) {
            showErrorPopup(bundle.getString("popup.errorSearchNotes"));
        }
    }

    public void saveNote() {
            if (this.nosaving || currentNote == null) return;

        BasicNote tmp = new BasicNote();
        tmp.setTo(currentNote);
        undoList.add(tmp);
        undoForbiddenDelete = false;
            try {
                BasicNote updatedNote = noteService.updateNote(currentNote);
                synchronizationControl.sendNote(currentNote);
                updatePreview(currentNote.getContent());
                tagService.updateGlobalTags(noteService.getAllNotes());
                populateSelectTagsMenu();
            } catch (Exception e) {
                showErrorPopup(bundle.getString("popup.errorAutoSave"));
                e.printStackTrace();
            }
        }

    @FXML
    public void deleteNotePopup() {
        if (currentNote == null) {
            showErrorPopup(bundle.getString("popup.errorSelectDelete"));
            return;
        }

        Stage stage;
        Parent root = null;

        stage = new Stage();

        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("DeleteNote.fxml"));
            root = loader.load();

            // Get the controller for the pop-up
            DeleteNote deleteNoteCtrl = loader.getController();

            // Pass a reference to this controller
            deleteNoteCtrl.setControllers(this, noteService);

        } catch (IOException e) {
            // Handle the case where the FXML file could not be loaded
            showErrorPopup(bundle.getString("popup.errorLoadingFXML"));
            return;
        } catch (NullPointerException e) {
            // Handle the case where the FXML file could not be found (null resource)
            showErrorPopup(bundle.getString("popup.errorNotFound"));
            return;
        }

        stage.setScene(new Scene(root));

        // logo of the app
        try {
            stage.getIcons().add(new Image(Objects.requireNonNull(getClass().getResourceAsStream("AppLogo.png"))));
        } catch (NullPointerException e) {
            showErrorPopup(bundle.getString("popup.iconNotFound"));
        }
        stage.setTitle("Delete Note"); // title of the pop-up scene
        stage.setResizable(false); // makes the pop-up window to not change size

        stage.initModality(Modality.APPLICATION_MODAL); //this makes it a pop-up
        stage.initOwner(newNote.getScene().getWindow()); // newNote button was the owner of this action
        stage.showAndWait(); // waits - takes control of the application until we dismiss it

    }

    @FXML
    public void deleteNote() {
            if (currentNote == null) {
                showErrorPopup(bundle.getString("popup.errorSelectDelete"));
                return;
            }

        try {
            noteService.deleteNote(currentNote); // Delete from backend
            synchronizationControl.broadcastDelete(currentNote);
            contentArea.clear(); // Clear the content
            titleField.clear(); // Clear the title field (if added)
            contentArea.setEditable(false);
            currentNote = null; // Reset the current note
            notesList.getItems().remove(currentNote); // Remove from ListView
            loadNotesToList();
            showInformationPopup("Info: Note deleted successfully");
            titleField.setEditable(false);
            currentNote = null;
            mediaBox.setItems(FXCollections.observableArrayList()); // Clear the list if the note is null or has no media
            undoForbiddenDelete = true;
            undoList.clear();
            rerender();
            // Select the next note in the list, if available
            if (!notesList.getItems().isEmpty()) {
                notesList.getSelectionModel().selectFirst();
                currentNote = notesList.getSelectionModel().getSelectedItem();
                if (currentNote != null) {
                    // Load details of the selected note
                    loadNoteDetails(currentNote);
                }
            }

            // Optionally show a success popup (commented out as per your original code)
            // showInfoPopup("Success", "Note deleted successfully.");
        } catch (Exception e) {
            showErrorPopup(bundle.getString("popup.errorDeleteNote"));
        }
    }
/// ///////////////////




    @FXML
    public void addMedia() throws IOException{
        if (currentNote != null) {

            try{

            // Create the FileChooser
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select an Image or Audio File");

            // Explicit filters
            FileChooser.ExtensionFilter pngFilter = new FileChooser.ExtensionFilter("PNG Files (*.png)", "*.png");
            FileChooser.ExtensionFilter jpgFilter = new FileChooser.ExtensionFilter("JPG Files (*.jpg, *.jpeg)", "*.jpg", "*.jpeg");
            FileChooser.ExtensionFilter mp3Filter = new FileChooser.ExtensionFilter("MP3 Audio Files (*.mp3)", "*.mp3");

            // Combined filter for all supported files
            FileChooser.ExtensionFilter allFilter = new FileChooser.ExtensionFilter(
                    "All Supported Files (*.png, *.jpg, *.jpeg, *.mp3)", "*.png", "*.jpg", "*.jpeg", "*.mp3");

            // Add filters to FileChooser
            fileChooser.getExtensionFilters().addAll(allFilter, pngFilter, jpgFilter, mp3Filter);

            // Open the file chooser dialog
            Stage stage = new Stage(); // Replace with your actual stage reference
            File selectedFile = fileChooser.showOpenDialog(stage);

            // Handle file selection
            if (selectedFile != null) {
                FileEntity fileEntity = new FileEntity();
                fileEntity.setContent(Files.readAllBytes(selectedFile.toPath()));

                String filePath = selectedFile.getAbsolutePath();
                fileEntity.setName(fileNameTrimmer(filePath));

                String fileType = Files.probeContentType(selectedFile.toPath());
                fileEntity.setType(fileType);

                fileEntity.setNote(this.currentNote);

                for(FileEntity file: fileEntityServerUtils.getFilesFromNote(currentNote)){
                    if (file.getName().equals(fileEntity.getName())){
                        showErrorPopup(bundle.getString("popup.errorAlreadyAddedFile"));
                        return;
                    }
                }

                System.out.println(fileEntity.getType());

                System.out.println("File added: " + fileEntity.getName() + " to note: " + this.currentNote.getTitle());
                System.out.println(this.currentNote.fileNames());

                LocalDate currentDate = LocalDate.now();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
                String formattedDate = currentDate.format(formatter);


                LocalTime currentTime = LocalTime.now();
                formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
                String formattedTime = currentTime.format(formatter);

                fileEntity.setDate(formattedDate);
                fileEntity.setTime(formattedTime);

                String formattedSize = getReadableFileSize(fileEntity.getContent().length);

                fileEntity.setSize(formattedSize);


//                System.out.println("File added on " + fileEntity.getDate() + " at " + fileEntity.getTime() + '\n'
//                                        + "of file type " + fileType + '\n'
//                                        + "of size " + fileEntity.getSize() + '\n');

                fileEntity = fileEntityServerUtils.storeFileEntity(currentNote.id, this.currentNote.getTitle(), fileEntity);

                this.nosaving = true;
                FileEntity f2 = new FileEntity();
                f2.setToNoContent(fileEntity);
                this.currentNote.addFileEntity(f2);
                showMedia(this.currentNote);

                String trimmedName = URLEncoder.encode(fileEntity.getName(), StandardCharsets.UTF_8).replaceAll("\\+", "%20");

                String filePathThing = "";

                if (fileEntity.getType().contains("image")) {
                    filePathThing += "!";
                }

                filePathThing += "[" + fileEntity.getName() + "](" +
                        fileEntityServerUtils.getServerAddress() +
                        "api/files/" + currentNote.id+URLEncoder.encode(this.currentNote.getTitle(), StandardCharsets.UTF_8).replaceAll("\\+", "%20") + "/data/" +
                        trimmedName + ")\n";
                System.out.println("File link thingy: " + filePathThing + fileEntity.getType());


                int caretPosition = contentArea.getCaretPosition();
                String fullText = contentArea.getText();

                // Determine start and end of the current line
                int lineStart = fullText.lastIndexOf('\n', caretPosition - 1);
                lineStart = (lineStart == -1) ? 0 : lineStart + 1; // Handle start of text
                int lineEnd = fullText.indexOf('\n', caretPosition);
                lineEnd = (lineEnd == -1) ? fullText.length() : lineEnd;

                String currentLine = fullText.substring(lineStart, lineEnd).trim();

                if (!currentLine.isEmpty()) {
                    // Add a newline before the text if the row is not empty
                    contentArea.insertText(caretPosition, "\n" + filePathThing);
                } else {
                    // Just insert the text if the row is empty
                    contentArea.insertText(caretPosition, filePathThing);
                }

                this.currentNote.setContent(contentArea.getText());

                updatePreview(currentNote.getContent());
                this.contentArea.setText(currentNote.getContent());
                this.nosaving = false;
                this.saveNote();

                showInformationPopup("Info: File added successfully!");
                }

            }catch(OutOfMemoryError e){
                showErrorPopup(bundle.getString("popup.errorFileSize"));
            }
        }else{
            showErrorPopup(bundle.getString("popup.errorNoSelection"));

        }
    }


    /**
     * Converts the size in bytes to a human-readable format.
     *
     * @param size the size in bytes
     * @return the formatted size as a string
     */
    public static String getReadableFileSize(long size) {
        final String[] units = {"B", "KB", "MB", "GB", "TB"}; // Units
        int unitIndex = 0;
        double adjustedSize = size;

        // Loop to determine appropriate unit
        while (adjustedSize >= 1024 && unitIndex < units.length - 1) {
            adjustedSize /= 1024;
            unitIndex++;
        }

        // Format the result to 2 decimal places
        return String.format("%.2f %s", adjustedSize, units[unitIndex]);
    }

    /**
     * Populates the mediaBox ListView with all media file entities associated with the given note.
     *
     * @param note The note whose media file entities are to be displayed.
     */
    public void showMedia(BasicNote note) {
        if (note == null) {
            showErrorPopup(bundle.getString("popup.errorAddMedia"));
            mediaBox.setItems(FXCollections.observableArrayList()); // Clear the list if the note is null or has no media
            return;
        }
        if(note.getFileEntityList() == null){
            mediaBox.setItems(FXCollections.observableArrayList()); // Clear the list if the note is null or has no media
            return;
        }

        // Extract file names from the fileEntityList of the note
        List<String> mediaFileNames = note.getFileEntityList()
                .stream()
                .map(FileEntity::getName) // Assuming FileEntity has a getFileName() method
                .collect(Collectors.toList());

        // Populate the ListView with the file names
        mediaBox.setItems(FXCollections.observableArrayList(mediaFileNames));
    }



    public String fileNameTrimmer(String name) {
        File file = new File(name);
        String fileName = file.getName();
        return fileName;
    }

    /**
     * Adds a context menu to the mediaBox ListView to allow users to rename, delete, or download files.
     */
    public void setupMediaContextMenu() {
        // Create the context menu
        ContextMenu contextMenu = new ContextMenu();

        // Create menu items for the context menu
        MenuItem addLinkItem = new MenuItem("Add Link");
        MenuItem renameItem = new MenuItem("Rename");
        MenuItem deleteItem = new MenuItem("Delete");
        MenuItem downloadItem = new MenuItem("Download");
        MenuItem propertiesItem = new MenuItem("Properties");

        // Add menu items to the context menu
        contextMenu.getItems().addAll(addLinkItem, renameItem, deleteItem, downloadItem, propertiesItem);

        mediaBox.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        // Set an event handler for right-clicks on the ListView
        mediaBox.setCellFactory(lv -> {
            ListCell<String> cell = new ListCell<>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty ? null : item);
                    if (isSelected()) {
                        setTextFill(Color.WHITE); // White text for selected items
                        setStyle("-fx-background-color: #606060;"); // Optional: set background color for selection
                    } else {
                        setTextFill(Color.BLACK); // Default text color
                        setStyle("-fx-background-color: transparent;"); // Reset background
                    }
                }
            };

            // Add the context menu to each cell
            cell.setOnContextMenuRequested(event -> {
                if (!cell.isEmpty()) {
                    contextMenu.show(cell, event.getScreenX(), event.getScreenY());
                }
            });

            cell.setOnMouseClicked(event -> {
                // Define what happens when the user right-clicks
                System.out.println("Right-click action triggered!");
            });

            return cell;
        });

        // Handle the "Add Link" action
        addLinkItem.setOnAction(event -> {
            String selectedFile = (String) mediaBox.getSelectionModel().getSelectedItem();
            if(selectedFile != null) {
                addLinkFile(selectedFile);
            }
        });

        // Handle the "Rename" action
        renameItem.setOnAction(event -> {
            String selectedFile = (String) mediaBox.getSelectionModel().getSelectedItem();
            if (selectedFile != null) {
                renameFile(selectedFile);
            }
        });

        // Handle the "Delete" action
        deleteItem.setOnAction(event -> {
            String selectedFile = (String) mediaBox.getSelectionModel().getSelectedItem();
            if (selectedFile != null) {
                deleteFile(selectedFile);
            }
        });

        // Handle the "Download" action
        downloadItem.setOnAction(event -> {
            String selectedFile = (String) mediaBox.getSelectionModel().getSelectedItem();
            if (selectedFile != null) {
                try {
                    downloadFile(selectedFile);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });

        propertiesItem.setOnAction(event -> {
            String selectedFile = (String) mediaBox.getSelectionModel().getSelectedItem();
            if (selectedFile != null) {
                propertiesFile(selectedFile);
            }
        });

    }

    private void showAddLinkDialog() { }

    private void addLinkFile(String selectedFile) {
        List<FileEntity> allFiles = fileEntityServerUtils.getFilesFromNote(this.currentNote);
        for (FileEntity fileEntity : allFiles) {
            if (fileEntity.getName().equals(selectedFile)) {
                String trimmedName = URLEncoder.encode(fileEntity.getName(), StandardCharsets.UTF_8).replaceAll("\\+", "%20");

                String filePathThing = "";

                if (fileEntity.getType().contains("image")) {
                    filePathThing += "!";
                }

                filePathThing += "[" + fileEntity.getName() + "](" +
                        fileEntityServerUtils.getServerAddress() +
                        "api/files/" + currentNote.id+ URLEncoder.encode(this.currentNote.getTitle(), StandardCharsets.UTF_8).replaceAll("\\+", "%20") + "/data/" +
                        trimmedName + ")\n";
                System.out.println("File link thingy: " + filePathThing + fileEntity.getType());


                int caretPosition = contentArea.getCaretPosition();
                String fullText = contentArea.getText();

                // Determine start and end of the current line
                int lineStart = fullText.lastIndexOf('\n', caretPosition - 1);
                lineStart = (lineStart == -1) ? 0 : lineStart + 1; // Handle start of text
                int lineEnd = fullText.indexOf('\n', caretPosition);
                lineEnd = (lineEnd == -1) ? fullText.length() : lineEnd;

                String currentLine = fullText.substring(lineStart, lineEnd).trim();

                if (!currentLine.isEmpty()) {
                    // Add a newline before the text if the row is not empty
                    contentArea.insertText(caretPosition, "\n" + filePathThing);
                } else {
                    // Just insert the text if the row is empty
                    contentArea.insertText(caretPosition, filePathThing);
                }


                this.currentNote.setContent(contentArea.getText());
                updatePreview(this.currentNote.getContent());
                showMedia(this.currentNote);
                showInformationPopup("Info: File link added!");
            }

        }
    }

    private void deleteFile(String selectedFile) {
        List<FileEntity> allFiles = fileEntityServerUtils.getFilesFromNote(this.currentNote);
        for (FileEntity fileEntity : allFiles) {
            if (fileEntity.getName().equals(selectedFile)) {
                fileEntityServerUtils.deleteFileEntity(currentNote.id, this.currentNote.getTitle(), fileEntity);
                String trimmedName = URLEncoder.encode(fileEntity.getName(), StandardCharsets.UTF_8).replaceAll("\\+", "%20");

                String filePathThing = "";

                if(fileEntity.getType().contains("image")) {
                    filePathThing += "!";
                }

                filePathThing += "[" + fileEntity.getName() + "](" +
                        fileEntityServerUtils.getServerAddress() +
                        "api/files/" +currentNote.id+ URLEncoder.encode(this.currentNote.getTitle(), StandardCharsets.UTF_8).replaceAll("\\+", "%20") + "/data/" +
                        trimmedName + ")\n";

                String editorResult = this.currentNote.getContent().replace(filePathThing, "");

                this.nosaving = true;
                currentNote.fileEntityList.remove(fileEntity);
                this.currentNote.setContent(editorResult);

                contentArea.setText(this.currentNote.getContent());
                updatePreview(this.currentNote.getContent());
                showMedia(this.currentNote);
                this.nosaving = false;
                this.saveNote();
                undoList.clear();
                undoForbiddenDelete = true;
                showInformationPopup("Info: File deleted successfully!");
            }
        }
    }

    private void downloadFile(String fileName) throws IOException {
        FileEntity fileEntity = new FileEntity();
        List<FileEntity> allFiles = fileEntityServerUtils.getFilesFromNote(this.currentNote);
        for(FileEntity file : allFiles) {
            if (file.getName().equals(fileName)) {
                fileEntity = file;
                break;
            }
        }
        Stage stage = new Stage();

        // Create and configure a FileChooser
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose Save Location");

        // Set initial file name in the save dialog
        fileChooser.setInitialFileName(fileEntity.getName());

        // Show the save dialog and get the selected file
        File selectedFile = fileChooser.showSaveDialog(stage);
        if (selectedFile == null) {
            System.out.println("File save operation was canceled.");
            return; // Exit if the user cancels the operation
        }

        // Write the file content to the chosen location
        try (FileOutputStream fileOutputStream = new FileOutputStream(selectedFile)) {
            fileOutputStream.write(fileEntity.getContent());
        }

        System.out.println("File downloaded successfully to: " + selectedFile.getAbsolutePath());
        showInformationPopup("Info: File downloaded successfully!");
    }

    private void renameFile(String selectedFile) {
        // Create a new Stage (Popup Window)
        Stage popupStage = new Stage();
        popupStage.initModality(Modality.APPLICATION_MODAL);
        popupStage.setTitle(getNameBeforeDot(selectedFile));

        // Label at the top
        Label titleLabel = new Label("Rename File");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: 700; -fx-font-family: 'Comic Sans MS'");

        // Input field for renaming the file
        TextField inputField = new TextField();
        inputField.setPromptText(getNameBeforeDot(selectedFile));
        inputField.setText(getNameBeforeDot(selectedFile));
        inputField.setStyle("-fx-background-radius: 15; -fx-font-family: 'Comic Sans MS'; -fx-font-weight: 700");

        // Red error label (initially invisible)
        Label errorLabel = new Label("");
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px; -fx-font-family: 'Comic Sans MS'; -fx-font-weight: 700;");

        // Cancel and Confirm buttons (inverted positions)
        Button cancelButton = new Button("Cancel");
        cancelButton.setStyle("-fx-background-radius: 10; -fx-background-color:#676767; -fx-text-fill: white;  -fx-font-size: 14px; -fx-font-family: 'Comic Sans MS'; -fx-font-weight: 700; -fx-padding: 6 12; -fx-border-color: black; -fx-border-radius: 10");
        cancelButton.setMinWidth(100);

        Button confirmButton = new Button("Confirm");
        confirmButton.setStyle("-fx-background-radius:10; -fx-background-color:#676767; -fx-text-fill: white;  -fx-font-size: 14px; -fx-font-family: 'Comic Sans MS'; -fx-font-weight: 700; -fx-padding: 6 12; -fx-border-color: black; -fx-border-radius: 10");
        confirmButton.setMinWidth(100);

        HBox buttonBox = new HBox(40, cancelButton, confirmButton); // Cancel on the left, Confirm on the right
        buttonBox.setAlignment(Pos.CENTER);

        // VBox layout for the popup
        VBox popupLayout = new VBox(15, titleLabel, inputField, errorLabel, buttonBox);
        popupLayout.setAlignment(Pos.CENTER);
        popupLayout.setStyle("-fx-padding: 20;");

        // Store the new file name
        final String[] newFileName = {null};

        // Confirm button action
        confirmButton.setOnAction(e -> {
            String ogInput = inputField.getText().trim();
            String input = ogInput + "." + getFileExtension(selectedFile);

            List<FileEntity> allFiles = fileEntityServerUtils.getFilesFromNote(this.currentNote);
            boolean fileNameExists = false;
            // Validate input
            if (ogInput.isEmpty()) {
                errorLabel.setText("File name cannot be empty.");
                return;
            } else if (ogInput.equals(getNameBeforeDot(selectedFile))) {
                errorLabel.setText("New file name cannot be the same as the current file name.");
                return;
            } else
                for (FileEntity fileEntity : allFiles) {
                    if (getNameBeforeDot(fileEntity.getName()).equals(ogInput)) {
                        fileNameExists = true;
                        break;
                    }
                }
            if (fileNameExists) {
                errorLabel.setText("A file with this name already exists.");
                return;
            }
            newFileName[0] = input; // Save the new file name
            if(newFileName[0] != null) {
                System.out.println("New file name: " + newFileName[0]);
                fileEntityServerUtils.renameFileEntity(currentNote.id, this.currentNote.getTitle(), selectedFile, ogInput);
                System.out.println(ogInput);
                List<FileEntity> files = this.currentNote.getFileEntityList();
                for(FileEntity fileEntity : files) {
                    if(fileEntity.getName().equals(selectedFile)) {

                        String trimmedName = URLEncoder.encode(fileEntity.getName(), StandardCharsets.UTF_8).replaceAll("\\+", "%20");

                        String filePathThing = "";

                        if(fileEntity.getType().contains("image")) {
                            filePathThing += "!";
                        }

                        filePathThing += "[" + fileEntity.getName() + "](" +
                                fileEntityServerUtils.getServerAddress() +
                                "api/files/" + currentNote.id+ URLEncoder.encode(this.currentNote.getTitle(), StandardCharsets.UTF_8).replaceAll("\\+", "%20") + "/data/" +
                                trimmedName + ")\n";

                        fileEntity.setName(newFileName[0]);
                        String newTrimmedName = URLEncoder.encode(newFileName[0], StandardCharsets.UTF_8).replaceAll("\\+", "%20");


                        String newFilePathThing = "";

                        if(fileEntity.getType().contains("image")) {
                            newFilePathThing += "!";
                        }

                        newFilePathThing += "[" + newFileName[0] + "](" +
                                fileEntityServerUtils.getServerAddress() +
                                "api/files/" + currentNote.id+ URLEncoder.encode(this.currentNote.getTitle(), StandardCharsets.UTF_8).replaceAll("\\+", "%20") + "/data/" +
                                newTrimmedName + ")\n";

                        String editorResult = this.currentNote.getContent().replace(filePathThing, newFilePathThing);

                        contentArea.setText(editorResult);

                        this.currentNote.setContent(contentArea.getText());

                        updatePreview(currentNote.getContent());
                        this.contentArea.setText(currentNote.getContent());
                        this.nosaving = false;
                        this.saveNote();

                        showMedia(this.currentNote);
                        showInformationPopup("Info: File renamed successfully");

                    }
                }
                popupStage.close();
            }
        });


        // Cancel button action
        cancelButton.setOnAction(e -> popupStage.close());

        // Explicitly set properties to prevent full-screen behavior
        popupStage.setResizable(false);
        popupStage.setFullScreen(false);
        popupStage.setMaximized(false);

        Scene popupScene = new Scene(popupLayout, 400, 300);
        popupStage.setScene(popupScene);
        popupStage.showAndWait();

    }

    public void propertiesFile(String selectedFile) {
        List<FileEntity> files = fileEntityServerUtils.getFilesFromNote(this.currentNote);
        FileEntity file = new FileEntity();
        for(FileEntity fileEntity : files) {
            if(fileEntity.getName().equals(selectedFile)) {
                file = fileEntity;
            }
        }

        String result = "File added on " + file.getDate() + " at " +file.getTime() + "\n\n"
                + "File type: " + file.getType() + "\n\n"
                + "File size: " + file.getSize() + "\n\n";

        // Create a new Stage (pop-up window)
        Stage popupStage = new Stage();

        popupStage.setTitle(file.getName()); // Set the title to the file name

        // Create a VBox to hold the description
        VBox layout = new VBox(10); // 10px spacing between elements
        layout.setStyle("-fx-padding: 15; -fx-alignment: center;");

        // Create labels for the title and description
        Label titleLabel = new Label("File Name: " + file.getName());
        titleLabel.setStyle("-fx-font-size: 16; -fx-font-weight: 700; -fx-font-family: \"Comic Sans MS\"; ");

        Label descriptionLabel = new Label(result);
        descriptionLabel.setStyle("-fx-font-size: 14; -fx-font-family: \"Comic Sans MS\"");

        // Add labels to the VBox
        layout.getChildren().addAll(titleLabel, descriptionLabel);

        // Create a Scene for the pop-up
        Scene scene = new Scene(layout, 400, 200); // Width 300px, Height 150px
        popupStage.setScene(scene);

        // Explicitly set properties to prevent full-screen behavior
        popupStage.setResizable(false);
        popupStage.setFullScreen(false);
        popupStage.setMaximized(false);

        // macOS-specific: Set the pop-up as a utility window
        popupStage.initStyle(StageStyle.UTILITY);

        // Ensure it always opens at the center of the screen
        popupStage.centerOnScreen();

        // Make the pop-up modal (blocks interaction with other windows)
        popupStage.initModality(Modality.APPLICATION_MODAL);

        // Show the pop-up
        popupStage.showAndWait();

    }

    public static String getFileExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex != -1 && dotIndex < fileName.length() - 1) {
            return fileName.substring(dotIndex + 1); // Extract everything after the dot
        }
        return ""; // No extension found
    }

    // Method to get the name before the dot
    public static String getNameBeforeDot(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex != -1) {
            return fileName.substring(0, dotIndex); // Extract everything before the dot
        }
        return fileName; // Return the whole name if no dot is found
    }

//    /**
//     * this method shows the list of errors in the error box
//     * as well as tweaking the editability of the text area
//     */
//    public void showErrors() {
//        String listOfErrors = "";
//        for(String error: getErrors()) {
//            listOfErrors += error + "\n";
//        }
//        errorBox.setText(listOfErrors);
//    }

    /**
     * this method checks each row that is written in the text area
     * for Markdown formatting errors and proper syntax
     * and returns the error(s) for said row
     * Each error message is localized using the current language bundle.
     * to be used in showErrors
     *
     * @return an ArrayList of String error messages, where each message includes
     *         the line number and a description of the formatting error.
     *         Returns and empty list if no errors are found.
     */
    public List<String> getErrors() {
        List<String> errors = new ArrayList<>();

        String text = contentArea.getText();
        Scanner textAreaScanner = new Scanner(text);

        int index = 0;
        String lastLine = "";
        while(textAreaScanner.hasNextLine()) {
            String line = textAreaScanner.nextLine();
            if(!line.isBlank()) {
                if (!onlyHashtags(line) && !spaceAfterHashtag(line)) {
                    errors.add(String.format(bundle.getString("error.noSpaceHashtag"), index + 1));
                }
                if (!spaceAfterHyphen(line)) {
                    errors.add(String.format(bundle.getString("error.noSpaceHyphen"), index + 1));
                }
                if (!spaceAfterStar(line) && !symbolClosedCorrectly(line, '*')) {
                    errors.add(String.format(bundle.getString("error.noSpaceStar"), index + 1));
                }
                if (!spaceAfterNumberList(line)) {
                    errors.add(String.format(bundle.getString("error.noSpaceNumber"), index + 1));
                }
                if (onlyHashtags(line)) {
                    errors.add(String.format(bundle.getString("error.unfinishedHeader"), index + 1));
                }
                if(!underlinesSpacedCorrectly(line)) {
                    errors.add(String.format(bundle.getString("error.noWhitespace"), index + 1));
                }
                if(!symbolClosedCorrectly(line, '*')) {
                    errors.add(String.format(bundle.getString("error.starPlacement"), index + 1));
                }
                if(!symbolClosedCorrectly(line, '_')) {
                    errors.add(String.format(bundle.getString("error.underscorePlacement"), index + 1));
                }
            }
            // Check for missing space between paragraphs
            if (!spaceBetweenParagraphs(line, lastLine) && index != 0) {
                errors.add(String.format(bundle.getString("error.spaceParagraph"), index + 1));;
            }
            index++;
            lastLine = line;
        }
        return errors;
    }

    /**
     * checks if there is a space after the hashtag so it starts a new header
     * @param line line of text that is being checked
     * @return whether the error shows up or not
     */
    public boolean spaceAfterHashtag(String line) {
        if(line.charAt(0) == '#') {
            if(line.length() > 1) {
                int i = 1;
                while(i < line.length() && line.charAt(i) == '#') {
                    i++;
                }
                if(line.charAt(i) != ' ') {
                    return false;
                }
                return true;
            }
        }
        return true;
    }

    /**
     * checks if there is a space after the hyphen so it starts a new bullet item
     * @param line line of text that is being checked
     * @return whether the error shows up or not
     */
    public boolean spaceAfterHyphen(String line) {
        if(line.charAt(0) == '-') {
            if(line.length() == 1)
                return true;
            else if(line.charAt(1) != ' ')
                return false;
        }
        return true;
    }

    /**
     * checks if there is a space after the star so it starts a new bullet item
     * @param line line of text that is being checked
     * @return whether the error shows up or not
     */
    public boolean spaceAfterStar(String line) {
        if(line.charAt(0) == '*') {
            if(line.length() == 1)
                return true;
            else if(line.charAt(1) != ' ')
                return false;
        }
        return true;
    }

    /**
     * checks if there is a space after the number so it starts a new bullet item
     * @param line line of text that is being checked
     * @return whether the error shows up or not
     */
    public boolean spaceAfterNumberList(String line) {
        if(line.charAt(0) >= '1' && line.charAt(0) <= '9' && line.charAt(1) == '.') {
            if(line.length() == 2)
                return true;
            else if(line.charAt(2) != ' ')
                return false;
        }
        return true;
    }

    /**
     * checks if the line is full of hashtags (unfinished headers)
     * @param line line of text that is being checked
     * @return whether the error shows up or not
     */
    public boolean onlyHashtags(String line) {
        for(int i = 0; i < line.length(); i++) {
            if(line.charAt(i) != '#') {
                return false;
            }
        }
        return true;
    }


    /**
     * alternate checker for bullet lists ( - and * )
     * @param line line of text that is being checked
     * @return whether the error shows up or not
     */
    public boolean isBulletList(String line) {
        // Check if the line starts with '-' or '*' followed by a space
        return line.trim().startsWith("- ") || line.trim().startsWith("* ");
    }

    /**
     * alternate checker for numbered list
     * @param line line of text that is being checked
     * @return whether the error shows up or not
     */
    public boolean isNumberedList(String line) {
        // Check if the line starts with a number followed by '.' and a space
        return line.matches("^\\d+\\.\\s+.*");
    }

    /**
     * checks whether there is a space between 2 paragraphs
     * @param currentLine line of text that is being checked
     * @param lastLine line of text that is being checked
     * @return whether the error shows up or not
     */
    public boolean spaceBetweenParagraphs(String currentLine, String lastLine) {
        // If either line is blank, it's valid for separating paragraphs
        if (lastLine.isBlank() || currentLine.isBlank()) {
            return true;
        }

        // If either line is part of a list, no blank line is needed
        if (isBulletList(lastLine) || isBulletList(currentLine)
                || isNumberedList(lastLine) || isNumberedList(currentLine)) {
            return true;
        }

        // Otherwise, a blank line is required
        return false;
    }

    /**
     * checks if the symbols properly surround every sequence
     * Example 1: *yes* // true
     * Example 2: *yes** // false
     * @param line line that is being checked
     * @param symbol chosen to be checked
     * @return if the condition is true or not
     */
    private boolean symbolClosedCorrectly(String line, char symbol){
        int oneAst = 0; // italic
        int twoAst = 0; // bold
        int threeAst = 0; // bold and italic
        for(int i = 0; i < line.length(); i++){
            if(line.charAt(i) == '\\'){
                i++;
                continue;
            }
            int nrAst = 0;
            if(line.charAt(i) == symbol) {
                while (line.charAt(i) == symbol) {
                    nrAst++;
                    i++;
                    if(i == line.length())
                        break;
                }
                i--;
                if(nrAst == 1)
                    oneAst++;
                else
                if(nrAst % 2 == 0)
                    twoAst++;
                else
                    threeAst++;
            }
        }
        return oneAst % 2 == 0 && twoAst % 2 == 0 && threeAst % 2 == 0;
    }

    /**
     * checks if a sequence that is between underlines
     * is separated to the left and right
     * @param line line that is being checked
     * @return if the condition is true or not
     */
    private boolean underlinesSpacedCorrectly(String line){
        while(true){
            boolean ok = true;
            int first = -1;
            int lastUnderline = 0;
            while(ok){
                first = line.indexOf('_', lastUnderline);
                if(first == -1 || first == 0 || line.charAt(first - 1) != '\\') {
                    ok = false;
                }
                else
                    lastUnderline = first + 1;
            }
            ok = true;
            int second = -1;
            lastUnderline = line.length() - 1;
            while(ok){
                second = line.lastIndexOf('_', lastUnderline);
                if(second == -1 || second == 0 || line.charAt(second - 1) != '\\') {
                    ok = false;
                }
                else
                    lastUnderline = second - 1;
            }
            if(first == second)
                return true;
            if((first + 1 != line.length() && first != 0) && line.charAt(first - 1) != ' ')
                return false;
            if((second + 1 != line.length() && second != 0) && line.charAt(second + 1) != ' ')
                return false;
            line = line.substring(first + 1, second);
        }
    }


    //TODO Create a New Note Pop-up - create the note and add it to the list, error if title empty or taken

    /**
     * This method is called when the "newNote" button is clicked.
     * It opens a pop-up window with the scene in which a user can create a new note (the file NewNotes.fxml)
     * If the FXML file cannot be loaded, it logs an error message to the console.
     *
     * @param event the action event triggered by clicking the "newNote" button
     */
    @FXML
    private void createNotePopUp(ActionEvent event) {
        Stage stage;
        Parent root = null;

        stage = new Stage();

        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("CreateNote.fxml"));
            root = loader.load();

            // Get the controller for the pop-up
            CreateNote createNoteCtrl = loader.getController();

            // Pass a reference to this controller
            createNoteCtrl.setNotesCtrl(this);

        } catch (IOException e) {
            // Handle the case where the FXML file could not be loaded
            showErrorPopup(bundle.getString("popup.errorLoadingFXML"));
            return;
        } catch (NullPointerException e) {
            // Handle the case where the FXML file could not be found (null resource)
            showErrorPopup(bundle.getString("popup.errorNotFound"));
            return;
        }

        stage.setScene(new Scene(root));

        // logo of the app
        try {
            stage.getIcons().add(new Image(Objects.requireNonNull(getClass().getResourceAsStream("AppLogo.png"))));
        } catch (NullPointerException e) {
            showErrorPopup(bundle.getString("popup.iconNotFound"));
        }
        stage.setTitle("Create Note"); // title of the pop-up scene
        stage.setResizable(false); // makes the pop-up window to not change size

        stage.initModality(Modality.APPLICATION_MODAL); //this makes it a pop-up
        stage.initOwner(newNote.getScene().getWindow()); // newNote button was the owner of this action
        stage.showAndWait(); // waits - takes control of the application until we dismiss it

    }

    /**
     * Adds a new note to the notes list.
     *
     * @param note the name of the new note to add
     */
    public void addNoteToList(BasicNote note) {
        try {
            BasicNote created = noteService.createNote(note);
            showInformationPopup(bundle.getString("popup.infoNoteAddedSuccess"));
            notesList.getItems().add(created);
            synchronizationControl.broadcastCreate(created);
            notesList.getSelectionModel().select(note); //Selects the note that was just created

        } catch (Exception e) {
            showErrorPopup(bundle.getString("popup.errorAddingNote"));
        }
    }

    /**
     * Checks if a note with the specified title already exists in the list.
     *
     * @param title the title of the note to check for duplication
     * @return true if the title already exists, false otherwise
     */
    public boolean isTitleDuplicate(String title) {
        for (int i = 0; i<notesList.getItems().size(); ++i) {
            if (notesList.getItems().get(i).getTitle().equals(title)) {
                return true;
            }
        }
        return false;
    }

    public void loadNote(BasicNote note) throws Exception {
        this.currentNote = note;
        if(note != null){
            contentArea.setText(note.getContent());
            noteService.updateTagsAndReferences(note);
            System.out.println("Tags:" + note.getTags());
            System.out.println("References:" + note.getReferences());
            updatePreview(note.getContent());
        }
    }




    // TODO Multi-Collection methods:

    /**
     * Handles the editing of collections when the "Edit Collections" option is selected
     * from the collections combo box. Opens a pop-up window to manage collections.
     * The pop-up window is modal, preventing interaction with the main application
     * until it is closed. After the pop-up is closed, the second-to-last selected
     * collection is restored in the ComboBox.
     *
     * <p>This method loads the FXML file for the "EditCollections" view, initializes
     * the pop-up window, and handles error scenarios related to loading the FXML file
     * or setting the application icon.</p>
     *
     * @param event the ActionEvent triggered by selecting "Edit Collections" in the combo box
     */
    @FXML
    private void editCollections(ActionEvent event) {
        String selectedItem = collectionsComboBox.getValue();

        if ("Edit Collections".equals(selectedItem)) {
            Stage stage;
            Parent root = null;

            stage = new Stage();

            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("EditCollections.fxml"));
                root = loader.load();

                // Get the controller for the pop-up
                EditCollectionsCtrl editCollectionsCtrl = loader.getController();

                // Pass a reference to this controller
                editCollectionsCtrl.setNotesCtrl(this);
                editCollectionsCtrl.initialize(noteService);

            } catch (IOException e) {
                // Handle the case where the FXML file could not be loaded
                showErrorPopup(bundle.getString("popup.errorLoadingFXML"));
                return;
            } catch (NullPointerException e) {
                // Handle the case where the FXML file could not be found (null resource)
                showErrorPopup(bundle.getString("popup.errorNotFound"));
                return;
            }

            stage.setScene(new Scene(root));

            // Set the logo of the app for the pop-up window
            try {
                stage.getIcons().add(new Image(Objects.requireNonNull(getClass().getResourceAsStream("AppLogo.png"))));
            } catch (NullPointerException e) {
                showErrorPopup(bundle.getString("popup.iconNotFound"));
            }

            stage.setTitle("Edit Collections"); // Set the title of the pop-up window
            stage.setResizable(false);          // Prevent resizing of the pop-up window

            stage.initModality(Modality.APPLICATION_MODAL); // Makes the pop-up modal
            stage.initOwner(newNote.getScene().getWindow()); // Set the owner of the pop-up
            stage.showAndWait(); // Blocks the application until the pop-up is dismissed

            // After closing the pop-up, restore the second-to-last selected collection
            restoreSecondToLastSelectedCollection();
        }
    }


    /**
     * Loads the collections from the backend and populates the ComboBox with the titles of those collections.
     * It also adds custom entries like "All" and "Edit Collections" to the list.
     * After loading the collection titles, the method restores the last selected collection from user preferences
     * and sets it as the current selection in the ComboBox.
     */
    public void loadCollectionsToComboBox() {
        try {
            // Fetch the list of collections from the backend
            List<Collection> collections = noteService.getAllCollections();

            // Convert the list of collections to a list of collection titles
            List<String> collectionTitles = collections.stream()
                    .map(Collection::getTitle) // Extract the title from each collection
                    .collect(Collectors.toList());

            // Add custom entries like "All" and "Edit Collections"
            collectionTitles.add("All");
            collectionTitles.add("Edit Collections");

            // Set the items in the ComboBox
            collectionsComboBox.setItems(FXCollections.observableList(collectionTitles));

            restoreSelectedCollection();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Saves the currently selected collection to the user preferences.
     * It checks if there is a previously selected collection and moves it to the "second-to-last" position.
     * The current selection is then saved as the "last selected" collection.
     * This allows for tracking the last and second-to-last selected collections across application sessions.
     *
     * @param selectedCollection the collection that has been selected and should be saved as the last selected
     */
    public void saveSelectedCollection(String selectedCollection) {
        Preferences prefs = Preferences.userNodeForPackage(getClass());

        // Get the currently saved last selected collection
        String lastSelectedCollection = prefs.get("lastSelectedCollection", null);

        // If there's a valid last selected collection, move it to second-to-last
        if (lastSelectedCollection != null) {
            prefs.put("secondToLastSelectedCollection", lastSelectedCollection);
        }

        // Save the current selected collection as the last selected
        prefs.put("lastSelectedCollection", selectedCollection);
    }

    /**
     * Retrieves the last selected collection from user preferences and restores it in the ComboBox.
     * If there is a valid last selected collection stored in the preferences, it sets it as the current value
     * of the ComboBox, ensuring the selection is persistent across application sessions.
     */
    public void restoreSelectedCollection() {
        Preferences prefs = Preferences.userNodeForPackage(getClass());
        String lastSelectedCollection = prefs.get("lastSelectedCollection", null); // Get the saved value

        if (lastSelectedCollection != null) {
            if (!collectionsComboBox.getItems().contains(lastSelectedCollection)) {
                collectionsComboBox.setValue("All");
                reloadNotesFromServer();
                return;
            }
            collectionsComboBox.setValue(lastSelectedCollection);  // Restore the last selected value
        }
    }

    /**
     * Retrieves the second-to-last selected collection from user preferences and restores it in the ComboBox.
     * If there is a valid second-to-last selected collection stored in the preferences, it sets it as the current
     * value of the ComboBox, allowing for a fallback option in case the last selection is unavailable.
     */
    public void restoreSecondToLastSelectedCollection() {
        Preferences prefs = Preferences.userNodeForPackage(getClass());
        String secondToLastSelectedCollection = prefs.get("secondToLastSelectedCollection", null);

        // If there is a valid second-to-last selected item, set it
        if (secondToLastSelectedCollection != null) {
            if (!collectionsComboBox.getItems().contains(secondToLastSelectedCollection)) {
                collectionsComboBox.setValue("All");
                reloadNotesFromServer();
                return;
            }
            collectionsComboBox.setValue(secondToLastSelectedCollection);  // Restore the second-to-last selected value
        }
    }

    /**
     * Retrieves the collection selected from the combobox.
     *
     * This method iterates through all available collections and returns the first
     * collection whose title matches the selected value in the combobox. If no match
     * is found or if the combobox value is null or empty, it returns null.
     *
     * @return the matching collection, or null if no match is found or an error occurs.
     */
    public Collection getCollectionFromCombobox() {
        try {
            String selectedValue = collectionsComboBox.getValue();

            if (selectedValue == null || selectedValue.isEmpty() || selectedValue.equals("All")) {
                return null; // Return null if the combobox value is null or empty
            }

            // Iterate over the collections and find a match
            List<Collection> allCollections = noteService.getAllCollections();
            for (Collection collection : allCollections) {
                if (Objects.equals(selectedValue, collection.getTitle())) {
                    return collection; // Return the first matching collection
                }
            }

        } catch (Exception e) {
            // Log the exception and handle it as needed
            System.err.println("Error fetching collections: " + e.getMessage());
        }

        return null; // Return null if no match is found or if an exception occurs
    }

    /**
     * returns the default collection
     * @return the default collection
     */
    public Collection getDefaultCollection() throws Exception {
        return noteService.getDefaultCollection();
    }

    /**
     * Adds a new collection to the combo box.
     *
     * @param collection the collection to add
     */
    public void addCollectionToComboBox(Collection collection) {
        collectionsComboBox.getItems().addFirst(collection.getTitle());
    }

    public void modifyCollectionToComboBox(Collection selectedCollection, String newTitle) {
        // Find and remove the old title from the ComboBox
        collectionsComboBox.getItems().remove(selectedCollection.getTitle());

        // Add the new title to the ComboBox
        collectionsComboBox.getItems().addFirst(newTitle);
    }

    /**
     * Removes a collection from the combo box.
     *
     * @param collection the collection to remove
     */
    public void deleteCollectionFromComboBox(Collection collection) {
        collectionsComboBox.getItems().remove(collection.getTitle());
    }

    /**
     * Deletes a collection from the collections list and calls the backend to delete the collection.
     *
     * @param collection the collection to delete
     */
    public void deleteCollectionFromList(Collection collection) {
        try {
            noteService.deleteCollection(collection);
        } catch (Exception e) {
            showErrorPopup(bundle.getString("popup.errorDeletingCollect"));
        }
    }

    /**
     * Keyboard Shortcuts for different operations
     * @param event different Shortcuts
     */
    private void handleKeyboardShortcuts(KeyEvent event) {
        try {
            if (searchBar.isFocused() || contentArea.isFocused()) {
                if (event.getCode() == KeyCode.ESCAPE) {
                    if (contentArea.isFocused()) {
                        // Save the note and return focus to the search bar
                        saveNote();
                        Platform.runLater(() -> searchBar.requestFocus());
                    }
                    event.consume();
                } else if (event.getCode() == KeyCode.ENTER && searchBar.isFocused()) {
                    // Trigger search logic
                    search(new ActionEvent());

                    // Select the first note from the search results
                    if (!notesList.getItems().isEmpty()) {
                        notesList.getSelectionModel().select(0); // Select the first result
                        BasicNote selectedNote = notesList.getSelectionModel().getSelectedItem();
                        if (selectedNote != null) {
                            loadNoteIntoEditor(selectedNote);
                            Platform.runLater(() -> contentArea.requestFocus()); // Focus on contentArea
                        }
                    }
                    event.consume();
                }
                return;
            }

            if (event.isControlDown()) {
                switch (event.getCode()) {
                    case N -> createNewNote(); // Ctrl+N
                    case S -> saveCurrentNote(); // Ctrl+S
                    case F -> Platform.runLater(() -> searchBar.requestFocus()); // Ctrl+F
                    case D -> deleteSelectedNote(); // Ctrl+D
                    case UP -> cycleToNextCollection(true); // Ctrl+Up for previous collection
                    case DOWN -> cycleToNextCollection(false); // Ctrl+Down for next collection
                    case LEFT -> goToAdjacentNote(false); // Ctrl+Left for previous note
                    case RIGHT -> goToAdjacentNote(true); // Ctrl+Right for next note
                    case R -> renderMarkdown();  // Ctrl+R: Render Markdown in the editor
                    case L -> {
                        if (event.isShiftDown()) {
                            createNewCollection();
                        }
                    }  //Ctrl+Shift+L: Create a new collection
                }
            }

            if (event.getCode() == KeyCode.ESCAPE) {
                Platform.runLater(() -> searchBar.requestFocus()); // ESC
            }

            // Consume event only for shortcuts; let default behavior happen otherwise
            if (event.isControlDown() || event.getCode() == KeyCode.ESCAPE) {
                event.consume();
            }

        } catch (Exception e) {
            System.err.println("Error handling keyboard shortcut: " + e.getMessage());
        }
    }

    private void createNewNote() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Create Note");
        dialog.setHeaderText("Create a New Note");
        dialog.setContentText("Note Name:");

        dialog.showAndWait().ifPresent(noteName -> {
            if (noteName.trim().isEmpty()) {
                showErrorPopup(bundle.getString("popup.errorEmptyNoteName"));
                return;
            }

            try {
                BasicNote newNote = new BasicNote();
                newNote.setTitle(noteName);
                newNote.setContent("");

                // Save the note to the backend and get the saved note with a valid ID
                BasicNote savedNote = noteService.createNote(newNote);

                // Add the saved note to the ListView
                notesList.getItems().add(savedNote);
                notesList.getSelectionModel().select(savedNote);

                // Update the editor
                contentArea.clear();
                contentArea.setPromptText("Enter content for " + savedNote.getTitle());
                currentNote = savedNote;

                Platform.runLater(() -> contentArea.requestFocus());
                System.out.println("Created a new note: " + savedNote.getTitle());
            } catch (Exception e) {
                showErrorPopup(bundle.getString("popup.errorCreateNote"));
            }
        });
    }

    private void saveCurrentNote() {
        try {
            BasicNote selectedNote = notesList.getSelectionModel().getSelectedItem();
            if (selectedNote != null) {
                String content = contentArea.getText();
                selectedNote.setContent(content);
                // Logic to save content to backend or file
                System.out.println("Saved note: " + selectedNote.getTitle() + " with content: " + content);
            } else {
                System.out.println("No note selected to save.");
            }
        } catch (Exception e) {
            System.err.println("Error saving note: " + e.getMessage());
        }
    }

    private void deleteSelectedNote() {
        try {
            BasicNote selectedNote = notesList.getSelectionModel().getSelectedItem();
            if (selectedNote != null) {
                notesList.getItems().remove(selectedNote);
                contentArea.clear();
                System.out.println("Deleted note: " + selectedNote.getTitle());
            } else {
                System.out.println("No note selected to delete.");
            }
        } catch (Exception e) {
            System.err.println("Error deleting note: " + e.getMessage());
        }
    }

    /**
     * this method is to switch to next/previous note in the list
     * @param next up or down button
     */
    private void goToAdjacentNote(boolean next) throws Exception {
        int currentIndex = notesList.getSelectionModel().getSelectedIndex();
        if (currentIndex == -1 || notesList.getItems().isEmpty()) return;

        int newIndex = next
                ? (currentIndex + 1) % notesList.getItems().size()
                : (currentIndex - 1 + notesList.getItems().size()) % notesList.getItems().size();

        notesList.getSelectionModel().select(newIndex);
        BasicNote selectedNote = notesList.getSelectionModel().getSelectedItem();
        loadNote(selectedNote);

        collectionsComboBox.getSelectionModel().select(newIndex); // Update ComboBox
        System.out.println("Navigated to note: " + selectedNote.getTitle());
    }


    /**
     * This method is for fetching all notes of the selected collections
     * when cycling through different collections.
     */
    private void fetchCollections() {
        try {
            collections = noteService.getAllCollections().stream()
                    .map(Collection::getTitle)
                    .collect(Collectors.toList());

            if (!collections.isEmpty()) {
                currentCollectionIndex = 0;
                loadNotesForCollection(collections.get(currentCollectionIndex));
            } else {
                System.out.println("No collections found.");
            }
        } catch (Exception e) {
            System.err.println( "Failed to fetch collections: " + e.getMessage());
        }
    }

    /**
     * this method is to cycle through available collections
     * @param previous left or right button
     */
    private void cycleToNextCollection(boolean previous) {
        if (collections == null || collections.isEmpty()) {
            System.out.println("No collections available to cycle.");
            return;
        }

        currentCollectionIndex = previous
                ? (currentCollectionIndex - 1 + collections.size()) % collections.size()
                : (currentCollectionIndex + 1) % collections.size();

        // Fetch the current collection title
        String currentCollection = collections.get(currentCollectionIndex);

        // Set the selected item in the ComboBox to update its displayed value
        Platform.runLater(() -> collectionsComboBox.getSelectionModel().select(currentCollection));

        System.out.println("Switched to collection: " + currentCollection);
        loadNotesForCollection(currentCollection);
    }

    private void loadNotesForCollection(String collectionTitle) {
        try {
            // Fetch notes for the given collection
            List<BasicNote> notes = noteService.getNotesForCollection(collectionTitle);

            // Update the UI
            loadNotesToList();
            System.out.println("Loaded notes for collection: " + collectionTitle);
        } catch (Exception e) {
            System.err.println("Failed to load notes for collection: " + e.getMessage());
        }
    }

    private void setupNotesListKeyHandler() {
        notesList.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                BasicNote selectedNote = notesList.getSelectionModel().getSelectedItem();
                if (selectedNote != null) {
                    loadNoteIntoEditor(selectedNote);
                    System.out.println("Opened note: " + selectedNote.getTitle());
                }
            }
        });
    }

    private void renderMarkdown() {
        try {
            String markdownContent = contentArea.getText();
            String renderedHtml = markdownService.renderMarkdown(markdownContent);
            System.out.println("Rendered Markdown:\n" + renderedHtml);
            // Add logic to display the rendered HTML in the UI if needed
        } catch (Exception e) {
            System.err.println("Failed to render Markdown: " + e.getMessage());
        }
    }

    private void createNewCollection() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("New Collection");
        dialog.setHeaderText("Create a New Collection");
        dialog.setContentText("Enter collection name:");

        dialog.showAndWait().ifPresent(collectionName -> {
            if (collectionName.trim().isEmpty()) {
                showErrorPopup(bundle.getString("popup.errorEmptyCollectionName"));
                return;
            }

            try {
                // Create a new Collection object
                Collection newCollection = new Collection();
                newCollection.setTitle(collectionName);

                // Save the new collection to the backend
                Collection savedCollection = noteService.createCollection(newCollection);

                // Add the saved collection to the local list or UI
                addCollectionToComboBox(savedCollection);
                updateCollectionsInUI();

                System.out.println("Created and saved new collection: " + savedCollection.getTitle());
            } catch (Exception e) {
                showErrorPopup(bundle.getString("popup.errorSaveCollect"));
            }
        });
    }

    /**
     * this method is for update collections in collectionsCombobox when cycling to
     * a different collection.
     */
    private void updateCollectionsInUI() {
        if (collectionsList == null) {
            System.err.println(bundle.getString("popup.errorCollectNotInitial"));

            return;
        }

        // Clear the existing items in the ListView
        collectionsList.getItems().clear();

        // Add the updated list of collections
        if (collections != null && !collections.isEmpty()) {
            collectionsList.getItems().addAll((Collection) collections);
            System.out.println("Updated collections in the UI: " + collections);
        } else {
            System.out.println("No collections to display.");
        }
    }

    private void loadNoteIntoEditor(BasicNote note) {
        if (note != null) {
            contentArea.setText(note.getContent());
            Platform.runLater(() -> contentArea.requestFocus());
            System.out.println("Loaded note: " + note.getTitle());
        }
    }

    /**
     * Utility method to get the currently focused node.
     */
    private Node getFocusedNode() {
        return verticalNavigationNodes.stream()
                .filter(Node::isFocused)
                .findFirst()
                .orElse(null);
    }

    /**
     * this method is for keyboard navigation by Up or Down.
     * when focus is in content area, the navigation is disabled
     * so that editing in note can use up, down, left, right.
     * @param event pressing Up or Down
     */
    private void handleKeyboardNavigation(KeyEvent event) {
        Node focusedNode = getFocusedNode();

        // Allow internal navigation for TextArea
        if (focusedNode == contentArea) {
            return;
        }

        if (event.getCode() == KeyCode.UP) {
            moveFocusVertically(-1);
            event.consume();
        } else if (event.getCode() == KeyCode.DOWN) {
            moveFocusVertically(1);
            event.consume();
        }
    }

    /**
     * this method handles moving focus vertically.
     * @param direction press up or down
     */
    private void moveFocusVertically(int direction) {
        Node focusedNode = getFocusedNode();
        int currentIndex = verticalNavigationNodes.indexOf(focusedNode);
        if (currentIndex != -1) {
            int nextIndex = (currentIndex + direction + verticalNavigationNodes.size()) % verticalNavigationNodes.size();
            verticalNavigationNodes.get(nextIndex).requestFocus();
        }
    }

    private void moveFocusHorizontally(int direction) {
        Node focusedNode = getFocusedNode();
        int currentIndex = horizontalNavigationNodes.indexOf(focusedNode);
        if (currentIndex != -1) {
            int nextIndex = (currentIndex + direction + horizontalNavigationNodes.size()) % horizontalNavigationNodes.size();
            horizontalNavigationNodes.get(nextIndex).requestFocus();
        }
    }

    /**
     * this method sets the logic of navigation when collectionsCombobox is opened.
     * users can choose different collection by up or down and select it by
     * pressing enter.
     */
    private void setupCollectionsComboBoxNavigation() {
        collectionsComboBox.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                if (!collectionsComboBox.isShowing()) {
                    // Open the dropdown
                    collectionsComboBox.show();
                    highlightedIndex = collectionsComboBox.getSelectionModel().getSelectedIndex();
                    event.consume();
                } else {
                    // Select the currently highlighted item
                    if (highlightedIndex >= 0 && highlightedIndex < collectionsComboBox.getItems().size()) {
                        collectionsComboBox.getSelectionModel().select(highlightedIndex);
                        String selectedCollection = collectionsComboBox.getItems().get(highlightedIndex);
                        openCollection(selectedCollection); // Explicitly open the selected collection
                        collectionsComboBox.hide(); // Close the dropdown
                    }
                    event.consume();
                }
            } else if (event.getCode() == KeyCode.UP || event.getCode() == KeyCode.DOWN) {
                if (collectionsComboBox.isShowing()) {
                    // Move the highlight up or down
                    int itemCount = collectionsComboBox.getItems().size();
                    if (event.getCode() == KeyCode.UP) {
                        highlightedIndex = (highlightedIndex - 1 + itemCount) % itemCount;
                    } else if (event.getCode() == KeyCode.DOWN) {
                        highlightedIndex = (highlightedIndex + 1) % itemCount;
                    }

                    // Highlight without selecting
                    collectionsComboBox.setPromptText(collectionsComboBox.getItems().get(highlightedIndex)); // Temporary highlight
                    event.consume();
                }
            }

            // Prevent focus from being lost during cycling
            event.consume();
        });

        collectionsComboBox.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                // Reset the highlight when the focus is lost
                highlightedIndex = -1;
            }
        });
    }

    /**
     * this method handles opening collection.
     * @param collectionName the name of collection
     */
    private void openCollection(String collectionName) {
        try {
            List<BasicNote> notes = noteService.getNotesForCollection(collectionName);
            loadNotesToList();

            System.out.println("Opened collection: " + collectionName + ", with " + notes.size() + " notes.");
        } catch (Exception e) {
            showErrorPopup(bundle.getString("popup.errorLoadCollect"));
        }
    }

    /**
     * Clears the noteList and reloads the notes from the server
     */
    @FXML
    public void reloadNotesFromServer() {
        try {
            this.nosaving = true;
            notesList.getItems().clear();
            this.nosaving = false;
            notesList.getItems().addAll(noteService.getAllNotes());
            if (!notesList.getItems().isEmpty()) {
                notesList.getSelectionModel().selectFirst(); // Automatically select the first note if available
            }
        } catch (Exception e) {
            showErrorPopup(bundle.getString("popup.errorReloadingNotes"));
            e.printStackTrace();
        }
    }

    public void rerender() {
        currentNote =  notesList.getSelectionModel().getSelectedItem();
        if (currentNote != null) {
            titleField.setText(currentNote.getTitle()); // Populate the title
            contentArea.setText(currentNote.getContent()); // Populate the content
            contentArea.setEditable(true);
            titleField.setEditable(true);

            //
            showMedia(currentNote);

            // Update the Markdown preview
            updatePreview(currentNote.getContent());
        } else {
            titleField.clear();
            contentArea.clear();
            contentArea.setEditable(false);
            titleField.setEditable(false);
            webView.getEngine().loadContent("");
        }
    }

    public void loadNotesCollectionChangeCombobox() {
        try {
            // Fetch the list of collections from the backend
            List<Collection> collections = noteService.getAllCollections();

            // Convert the list of collections to a list of collection titles
            List<String> collectionTitles = collections.stream()
                    .map(Collection::getTitle) // Extract the title from each collection
                    .collect(Collectors.toList());

            // Set the items in the ComboBox
            changeCollectionCombobox.setItems(FXCollections.observableList(collectionTitles));

            Optional<Collection> c = noteService.getAllCollections().stream()
                            .filter(x -> Objects.equals(x.getID(), this.currentNote.getIdOfCollection()))
                            .findFirst();

            if (c.isEmpty()) {
                showErrorPopup(bundle.getString("popup.errorNoMatchingCollection"));

                return;
            }

            changeCollectionCombobox.setValue(c.get().getName());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void  changeSelectedNotesCollection(String newCollName) {
        if (currentNote == null)
            return;

        Optional<Collection> oldColl = null;
        try {
            oldColl = noteService.getAllCollections().stream()
                    .filter(c -> c.getName().equals(newCollName))
                    .findFirst();
        } catch (Exception e) {
            showErrorPopup(bundle.getString("popup.errorCurrentCollectionNotFound") + "("+e.getMessage()+")");
        }

        if (oldColl == null || oldColl.isEmpty()) {
            this.showErrorPopup(bundle.getString("popup.errorCollectionNotExist"));
        }

        Optional<Collection> newColl = null;
        try {
            newColl = noteService.getAllCollections().stream()
                    .filter(c -> c.getName().equals(newCollName))
                    .findFirst();
        } catch (Exception e) {
            showErrorPopup(bundle.getString("popup.errorLoadCollect") + "("+e.getMessage()+")");
        }

        if (newColl == null || newColl.isEmpty()) {
            this.showErrorPopup(bundle.getString("popup.errorCollectionNotExist"));
        }

        this.nosaving = true;
        this.currentNote.setIdOfCollection(newColl.get().getID());
        this.nosaving = false;
        this.saveNote();

        this.showInformationPopup("Note's collection set successfully");
    }

    public void setServerUtils(ServerUtils serverUtils) {
        this.serverUtils = serverUtils;
    }


    public void populateSelectTagsMenu() {
        // Clear existing tags
        //tagFilterMenu.getItems().clear();

        // Fetch all unique tags from the TagService
        Set<String> tags = tagService.getAllTags();

        // Add each tag as a CheckBox wrapped in a CustomMenuItem
        for (String tag : tags) {
            if (tagFilterMenu.getItems().stream().anyMatch(m -> (m instanceof CustomMenuItem cmi && cmi.getContent() instanceof CheckBox c && c.getText().equals(tag))))
                continue;
            CheckBox checkBox = new CheckBox(tag);
            checkBox.indeterminateProperty().set(false);
            checkBox.setAllowIndeterminate(false);
            checkBox.setSelected(false);
            checkBox.setOnAction(event -> {
                Platform.runLater(() -> {
                    if (!(event.getSource() instanceof CheckBox)) {
                        return;
                    }
                    onTagSelected();
                });
            });
            CustomMenuItem menuItem = new CustomMenuItem(checkBox);
            menuItem.setHideOnClick(false); // Keep the menu open while selecting tags
            tagFilterMenu.getItems().add(menuItem);
        }
    }

    @FXML
    public void onTagSelected() {
        try {
            // Collect selected tags
            List<String> selectedTags = new ArrayList<>();
            for (MenuItem item : tagFilterMenu.getItems()) {
                if (item instanceof CustomMenuItem menuItem) {
                    Node content = menuItem.getContent();
                    if (content instanceof CheckBox checkBox) {
                        if (checkBox.isSelected()) {
                            selectedTags.add(checkBox.getText());
                        }
                    }
                }
            }

            loadNotesToList();

            // If no tags are selected, show all notes
            if (selectedTags.isEmpty()) {
                return;
            }

            List<BasicNote> loadedNotes = notesList.getItems();

            // Filter notes by selected tags
            List<BasicNote> filteredNotes = loadedNotes.stream()
                    .filter(note -> {tagService.updateTagsForNoteContent(note); return true;})
                    .filter(note -> {
                        return note.getTags().containsAll(selectedTags);
                    })
                    .toList();

            System.out.println(filteredNotes);

            // Update notesList

            notesList.getItems().setAll(filteredNotes);

            // Automatically select the first note if the list is not empty
            if (!notesList.getItems().isEmpty()) {
                notesList.getSelectionModel().selectFirst();
            }

        } catch (Exception e) {
            showErrorPopup(bundle.getString("popup.errorFilterNotesByTags") + e.getMessage());
            throw new RuntimeException(e);
        }
    }



    private void loadNoteDetails(BasicNote note) throws Exception {
        if (note != null) {
            // Populate title and content fields with the note's data
            titleField.setText(note.getTitle());
            contentArea.setText(note.getContent());
            contentArea.setEditable(true);
            titleField.setEditable(true);

            // Update the Markdown preview
            updatePreview(note.getContent());

            // Optionally load additional details like media files
            showMedia(note);
        }
    }


    private void selectFirstNoteIfAvailable() throws Exception {
        if (!notesList.getItems().isEmpty()) {
            notesList.getSelectionModel().selectFirst();
            currentNote = notesList.getSelectionModel().getSelectedItem();
            if (currentNote != null) {
                loadNoteDetails(currentNote);
            }
        } else {
            clearNoteDetails();
        }
    }

    private void clearNoteDetails() {
        currentNote = null;
        titleField.clear();
        contentArea.clear();
        contentArea.setEditable(false);
        titleField.setEditable(false);
        webView.getEngine().loadContent("");
    }

    public void filterNotesBySelectedTags() {
        try {
            // Collect selected tags
            List<String> selectedTags = new ArrayList<>();
            for (MenuItem item : tagFilterMenu.getItems()) {
                if (item instanceof CustomMenuItem menuItem) {
                    Node content = menuItem.getContent();
                    if (content instanceof CheckBox checkBox && checkBox.isSelected()) {
                        selectedTags.add(checkBox.getText());
                    }
                }
            }

            // If no tags are selected, show all notes
            if (selectedTags.isEmpty()) {
                loadNotesToList();
                return;
            }

            // Filter notes to include only those with all selected tags
            List<BasicNote> filteredNotes = noteService.getAllNotes().stream()
                    .filter(note -> note.getTags().containsAll(selectedTags))
                    .collect(Collectors.toList());

            // Update notesList
            notesList.getItems().clear();
            notesList.getItems().addAll(filteredNotes);
        } catch (Exception e) {
            showErrorPopup(bundle.getString("popup.errorFilterNotesByTags") + e.getMessage());
        }
    }

    /*
     * The main function for reverting to earlier saved states of current note
     */
    @FXML
    public synchronized void undo() {
        if (currentNote == null)
            return;
        if (System.currentTimeMillis()-lastUndoTime < 350) {
            return;
        }
        lastUndoTime = System.currentTimeMillis();
        if (undoList.size() <= 1) {
            if (undoForbiddenDelete) {
                showErrorPopup("You can't undo deletion of notes or files");
                return;
            }
            showInformationPopup("You reached the end of the remembered actions which can be undone");
            return;
        }
        undoList.removeLast();
        BasicNote undone = undoList.getLast();
        int tmp = notesList.getItems().indexOf(currentNote);
        if (tmp == -1) {
            showErrorPopup("The note to undo not found in note list");
            return;
        }
        nosaving = true;
        notesList.getItems().set(tmp, undone);
        currentNote = undone;

        // Reload the UI to make sure the undone changes are shown to the user
        notesList.refresh();
        titleField.setText(currentNote.getTitle());
        contentArea.setText(currentNote.getContent());
        contentArea.setEditable(true);
        titleField.setEditable(false);
        loadNotesCollectionChangeCombobox();
        showMedia(currentNote);
        rerender();
        updatePreview(currentNote.getContent());
        nosaving = false;

        undoList.removeLast();
        saveNote();
    }
}
