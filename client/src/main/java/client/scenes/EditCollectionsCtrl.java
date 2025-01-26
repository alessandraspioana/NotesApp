package client.scenes;

import client.services.NoteService;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import commons.BasicNote;
import commons.Collection;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.scene.input.TransferMode;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The EditCollectionsCtrl class handles the functionality for the Edit Collections view.
 * This includes creating, deleting, and managing collections, as well as interacting with the main controller.
 */
@Singleton
public class EditCollectionsCtrl {

    @FXML
    private ListView<Collection> collectionsList;

    @FXML
    private Button createCollection;

    @FXML
    private Button deleteCollection;

    @FXML
    private Button makeDefault;

    @FXML
    private Button save;

    @FXML
    private TextField title;

    @FXML
    private TextField server;

    @FXML
    private TextField collection;

    @FXML
    private Label status;

    private NotesCtrl notesCtrl; // Reference to main controller
    private NoteService noteService;
    private List<Node> horizontalNavigationNodes;

    /**
     * Sets the reference to the main NotesCtrl controller.
     *
     * @param notesCtrl   the main controller
     */
    public void setNotesCtrl(NotesCtrl notesCtrl) {
        this.notesCtrl = notesCtrl;
    }

    /**
     * Initializes the controller by setting up the collections list with an observable array list.
     * @param noteService note service instance
     */
    @Inject
    @FXML
    public void initialize(NoteService noteService) {
        this.noteService = noteService;

        createCollection.setOnAction(event -> {
            try {
                createNewCollection();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        //Populate the listview with the existing collections
        repopulateListViewWithExistingCollections(null);

        // Set the fields(title, server, collection) with the selected collection's details
        populateFieldsWithCollectionDetails();

        //Update the collection fields("collection) in real time as the user is making changes to the title
        updateCollectionFieldsInRealTime();

        //Add listener for pressing the "Enter" key to lose focus
        title.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                // When "Enter" is pressed, lose focus from the titleField
                title.getParent().requestFocus();
                try {
                    createNewCollection();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        });

        // Automatically select the first note if the list is not empty
        if (!collectionsList.getItems().isEmpty()) {
            collectionsList.getSelectionModel().selectFirst();
        }

        // Ensure the ESC key closes the popup
        Platform.runLater(() -> {
            Stage stage = (Stage) createCollection.getScene().getWindow();
            stage.getScene().addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                if (event.getCode() == KeyCode.ESCAPE) {
                    stage.close(); // Close the stage when ESC is pressed
                }
            });
        });

        horizontalNavigationNodes = List.of(collectionsList, title);

        Platform.runLater(() -> {
            Scene scene = collectionsList.getScene();
            if (scene != null) {
                scene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyboardNavigation);
            } else {
                System.err.println("Scene is not attached to the collectionList.");
            }
        });

        // In Edit Collection Popup, Ctrl+D will delete the selected collection.
        Platform.runLater(() -> {
            Scene scene = collectionsList.getScene();
            if (scene != null) {
                scene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyboardShortcuts);
            } else {
                System.err.println("Scene is not attached to collectionsComboBox.");
            }
        });

    }

    @FXML
    private void saveCollectionChanges() throws Exception {
        Collection selectedCollection = collectionsList.getSelectionModel().getSelectedItem();

        if (selectedCollection == null) {
            return;
        }

        String newTitle = title.getText();

        if (newTitle.isEmpty()) {
            notesCtrl.showErrorPopup("Error: Title cannot be empty");
            return;
        }

        if(newTitle.equals(selectedCollection.getTitle())){
            return;
        }

        if (newTitle.equals("All") || newTitle.equals("Edit Collections")) {
            notesCtrl.showErrorPopup("Error: Reserved collection name");
            return;
        }

        // Check for duplicate titles using noteService
        List<Collection> existingCollections = noteService.getAllCollections(); // Fetch all collections
        boolean isDuplicate = existingCollections.stream()
                .anyMatch(coll -> coll.getTitle().equalsIgnoreCase(newTitle));

        if (isDuplicate) {
            status.setText("Collection title already exists");
            return;
        }

        // Add the collection to the combo box in NotesCtrl
        notesCtrl.modifyCollectionToComboBox(selectedCollection, newTitle);

        selectedCollection.setTitle(newTitle);

        try {
            noteService.updateCollectionTitle(selectedCollection);

            status.setText("Collection saved successfully!");
            status.setVisible(true);
        } catch (Exception e) {
            notesCtrl.showErrorPopup("Error: Failed to save collection ");
        }

        collectionsList.refresh();
    }

    @FXML
        public void makeCollectionDefault() throws Exception {
        for (Collection c: collectionsList.getItems()) {
            c.isDefault = false;
        }
        Collection c = collectionsList.getSelectionModel().getSelectedItem();
        if(c!=null){
        c.isDefault = true;
        noteService.setDefaultCollection(c);
        collectionsList.getItems().clear();
            repopulateListViewWithExistingCollections(c);
        }
    }


    /**
     * Handles the creation of a new collection.
     * <p>
     * This method fetches user input from text fields, performs validation
     * (e.g., checks for empty titles and duplicate collection titles), and
     * then creates a new collection using the {@code noteService}.
     * It also updates the UI components, including the ListView, ComboBox,
     * and the status message.
     * </p>
     *
     * @throws Exception if an error occurs during the collection creation process.
     */
    @FXML
    private void createNewCollection() throws Exception {
        // Get inputs from text fields
        String collectionTitle = title.getText();
        String collectionServer = server.getText();
        String collectionName = collection.getText();

        // Check for an empty title
        if (collectionTitle.isEmpty()) {
            notesCtrl.showErrorPopup("Error: Title can not be empty");
            return;
        }

        if (collectionTitle.equals("All") || collectionTitle.equals("Edit Collections")) {
            notesCtrl.showErrorPopup("Error: Reserved collection name");
            return;
        }

        // Check for duplicate titles using noteService
        List<Collection> existingCollections = noteService.getAllCollections(); // Fetch all collections
        boolean isDuplicate = existingCollections.stream()
                .anyMatch(coll -> coll.getTitle().equalsIgnoreCase(collectionTitle));

        if (isDuplicate) {
            notesCtrl.showErrorPopup("Error: Collection with this title already exists");
            return;
        }

        String statusStr = noteService.getCollectionStatus(collection.getText());
        status.setText(statusStr);
        status.setVisible(true);
        status.setWrapText(true);

        // Create a new Collection object
        Collection newCollection = new Collection();
        newCollection.setTitle(collectionTitle);
        newCollection.setNotes(new ArrayList<>());

        try {
            // Attempt to create the collection using noteService
            newCollection = noteService.createCollection(newCollection);

            // Add to the ListView in the pop-up
            collectionsList.getItems().add(newCollection);
            collectionsList.getSelectionModel().select(newCollection);

            // Update status
            status.setText("Collection created: " + collectionTitle);
            notesCtrl.showInformationPopup("Info: Collection '" + collectionTitle +"' created successfully");

            // Add the collection to the combo box in NotesCtrl
            notesCtrl.addCollectionToComboBox(newCollection);

        } catch (Exception e) {
            status.setText("Failed to create collection: " + e.getMessage());
            status.setVisible(true);
            status.setWrapText(true);
        }
    }

    /**
     * Handles the deletion of a selected collection.
     * <p>
     * This method retrieves the selected collection from the ListView,
     * deletes it from the server using the {@code noteService}, and updates the UI
     * components by removing the deleted collection from the ListView and ComboBox.
     * If an error occurs during the deletion process, it displays an error popup.
     * </p>
     */
    @FXML
    private void deleteCollection() throws Exception {

        // Get the selected collection from the ListView
        Collection selectedCollection = collectionsList.getSelectionModel().getSelectedItem();
        boolean collectionContainsNotes = false;

        if(selectedCollection!= null) {
            for (BasicNote note : noteService.getAllNotes()) {
            if (note.getIdOfCollection().equals(selectedCollection.getID())) {
                collectionContainsNotes = true;
                break;
            }
            }
        }else{
            return;
        }

        if (selectedCollection.isDefault) {
            status.setText("You can't delete the default collection");
            notesCtrl.showErrorPopup("Error: You can't delete the collection while it is marked as default!");
            return;
        }

        if (selectedCollection != null && !collectionContainsNotes) {
            try {
                // Call the service to delete the collection from the server
                noteService.deleteCollectionById(selectedCollection.getID());

                // After deletion, update the UI
                // Remove the collection from the ListView
                collectionsList.getItems().remove(selectedCollection);

                // Remove the collection from the combo box
                notesCtrl.deleteCollectionFromComboBox(selectedCollection);

                status.setText("Collection Deleted");
                notesCtrl.showInformationPopup("Info: Collection '" + selectedCollection.getTitle() + "' deleted successfully! ");

            } catch (Exception e) {
                // Handle any errors during deletion
                notesCtrl.showErrorPopup("Error: Failed to delete the collection ");
            }
        } else{
            status.setText("Collection contains notes and can not be deleted");
            notesCtrl.showErrorPopup("Error: Collection contains notes and can not be deleted!");
        }
    }


    /**
     * Populates the ListView with existing collections fetched from the NoteService.
     * <p>
     * This method retrieves a list of collections using the NoteService and adds them to the ListView.
     * Each collection is displayed with its title using a custom cell factory. If an error occurs during
     * fetching, it is logged to the console.
     * </p>
     */
    private void repopulateListViewWithExistingCollections(Collection selectedCollection){

        //Populate the listview with the existing collections
        try {
            // Fetch all existing collections using the NoteService
            List<Collection> existingCollections = noteService.getAllCollections();

            // Add the collections to the ListView
            collectionsList.getItems().addAll(existingCollections);

            collectionsList.setCellFactory(param -> {
                ListCell<Collection> cell = new ListCell<Collection>() {
                @Override
                    protected void updateItem(Collection item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty ? null : item.toString());

                        if (isSelected()) {
                            setTextFill(Color.WHITE); // White text for selected items
                            setStyle("-fx-background-color: #b4b4b4;"); // Optional: set background color for selection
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
                        for (int i = 0; i < collectionsList.getItems().size(); i++) {
                            if (collectionsList.getItems().get(i).toString().equals(draggedItem)) {
                                draggedIndex = i;
                                break;
                            }
                        }
                        int targetIndex = collectionsList.getItems().indexOf(cell.getItem());

                        if (draggedIndex != targetIndex && targetIndex != -1) {
                            Collections.swap(collectionsList.getItems(), draggedIndex, targetIndex);
                    }
                }
                    event.setDropCompleted(true);
                    event.consume();
                });

                return cell;
            });


            if (!collectionsList.getItems().isEmpty()) {
                collectionsList.getSelectionModel().select(selectedCollection);
            }
            else{
                if(selectedCollection == null){
                    collectionsList.getSelectionModel().selectFirst();
                }
            }


        } catch (Exception e) {
            // Handle exceptions (e.g., failed to fetch collections)
            System.err.println("Failed to populate collections: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Updates the collection-related fields in real-time as the user modifies the title field.
     * <p>
     * This method adds a listener to the title field that listens for text changes. When the text changes:
     * <ul>
     *     <li>The collection field is updated to a lowercase, hyphenated version of the title.</li>
     *     <li>The server field is updated with a default URL if the title is non-empty, or cleared if empty.</li>
     * </ul>
     */
    private void updateCollectionFieldsInRealTime(){
        title.textProperty().addListener((observable, oldValue, newValue) -> {
            // Convert the title to lowercase and replace spaces with hyphens
            collection.setText(newValue.toLowerCase().replace(" ", "-"));
            if (!newValue.isEmpty()) {
                server.setText("http://localhost:8080");
            } else {
                server.setText("");
            }
        });
    }


    /**
     * Populates the input fields with the details of the selected collection from the ListView.
     * <p>
     * This method adds a listener to the ListView's selection model. When a new collection is selected:
     * <ul>
     *     <li>The title field is updated with the selected collection's title.</li>
     *     <li>The server field is set with a default URL.</li>
     *     <li>The collection field is updated with a lowercase, hyphenated version of the collection title.</li>
     * </ul>
     * </p>
     */
    private void populateFieldsWithCollectionDetails() {

        collectionsList.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {

            if (newSelection != null) {
                // Set the fields with the selected collection's details
                title.setText(newSelection.getTitle());
                server.setText("http://localhost:8080/");
                collection.setText(newSelection.getTitle().toLowerCase().replace(" ", "-"));

            }
        });
    }

    /**
     * this method is for keyboard navigation in Edit Collection PopUp
     * Vertically, in the listView of collection list, user can use UP or Down to
     * choose different collection.
     */
    private void moveFocusHorizontally(int direction) {
        Node focusedNode = getFocusedNode();
        int currentIndex = horizontalNavigationNodes.indexOf(focusedNode);
        if (currentIndex != -1) {
            int nextIndex = (currentIndex + direction + horizontalNavigationNodes.size()) % horizontalNavigationNodes.size();
            horizontalNavigationNodes.get(nextIndex).requestFocus();
        }
    }

    private Node getFocusedNode() {
        return horizontalNavigationNodes.stream()
                .filter(Node::isFocused)
                .findFirst()
                .orElse(null);
    }

    /**
     * this method is for keyboard navigation in Edit Collection PopUp
     * Horizontally, pressing Left or Right would switch between collection list and title field.
     * @param event
     */
    private void handleKeyboardNavigation(KeyEvent event) {
        Node focusedNode = getFocusedNode();

        if (event.getCode() == KeyCode.LEFT) {
            moveFocusHorizontally(-1);
            event.consume();
        } else if (event.getCode() == KeyCode.RIGHT) {
            moveFocusHorizontally(1);
            event.consume();
        }
    }

    /**
     * this method is for deleting collection
     * when pressing Ctrl+D, the selected collection will be deleted.
     * @param keyEvent keyboard shortcuts
     */
    private void handleKeyboardShortcuts(KeyEvent keyEvent) {
        if(keyEvent.getCode() == KeyCode.D && keyEvent.isControlDown()){
            try {
                deleteCollection.fire();
            }
            catch(Exception e){
                System.err.println("Failed to delete collection: " + e.getMessage());
            }
        }
    }
}
