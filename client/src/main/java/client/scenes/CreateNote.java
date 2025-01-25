package client.scenes;

import commons.BasicNote;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

public class CreateNote {

    /**
     * The button used to go back to the main scene
     */
    @FXML
    private Button cancel;

    /**
     * The button used to trigger the creation of a new note.
     */
    @FXML
    private Button create;

    /**
     * The text field where the user can input the title for the new note.
     */
    @FXML
    private TextField noteName;

    /**
     * Reference to the main controller (NotesCtrl) that manages the list of notes.
     */
    private NotesCtrl notesCtrl; // Reference to main controller

    /**
     * Label used to display error messages to the user (e.g., empty title or duplicate note).
     */
    @FXML
    private Label errorMessage;

    /**
     * Sets the reference to the main NotesCtrl controller.
     *
     * @param notesCtrl the main controller
     */
    public void setNotesCtrl(NotesCtrl notesCtrl) {
        this.notesCtrl = notesCtrl;
    }

    /**
     * Handles the 'Create' button action - adds the new note to the main notes list.
     *
     * @param event the action event triggered by clicking the 'Create' button
     */
    @FXML
    private void createNote(ActionEvent event) throws Exception {
        if (notesCtrl != null) {

            try {
                BasicNote newNote;
                if (notesCtrl.getCollectionFromCombobox() == null) {
                    System.out.println(notesCtrl.getDefaultCollection());
                    newNote = new BasicNote(noteName.getText().trim(), notesCtrl.getDefaultCollection().getID());
                } else {
                    Long collectionId = notesCtrl.getCollectionFromCombobox().getID();
                    newNote = new BasicNote(noteName.getText().trim(), collectionId);
                }

                // Validate input
                if (newNote.getTitle().isEmpty()) {
                    // Show a warning for empty input
                    // Display error message
                    errorMessage.setText("Note title cannot be empty.");
                    errorMessage.setVisible(true);
                    errorMessage.setWrapText(true);
                    return;
                }

                // Check for duplicate titles
                if (notesCtrl != null && notesCtrl.isTitleDuplicate(newNote.getTitle())) {
                    // Show a warning for duplicate titles
                    errorMessage.setText("Note title already exists. Please choose a unique title.");
                    errorMessage.setVisible(true);
                    errorMessage.setWrapText(true);
                    return;
                }

                errorMessage.setVisible(false);

                if (!newNote.getTitle().isEmpty()) {
                    // Add the new note to the list in NotesCtrl
                    notesCtrl.addNoteToList(newNote);
                }

            } catch (NullPointerException e) {
                // Handle the case where getCollectionFromCombobox() or getID() is null
                System.err.println("Error: Collection from combobox or ID is null.");
                // Optionally, you could return or throw a custom exception here
            } catch (Exception e) {
                // Handle any other unexpected exceptions
                System.err.println("Unexpected error: " + e.getMessage());
                e.printStackTrace();  // Log the stack trace for debugging
            }
        }

        // Close the pop-up window
        Stage currentStage = (Stage) noteName.getScene().getWindow();
        currentStage.close();
    }

    /**
     * Closes the "Create Note" pop-up without creating a new note.
     *
     * @param event the action event triggered by clicking the 'Cancel' button
     */
    @FXML
    private void cancelPopUp(ActionEvent event) {
        // Get the current stage (the pop-up window)
        Stage currentStage = (Stage) cancel.getScene().getWindow();

        // Close the current stage
        currentStage.close();
    }

    /**
     * Initializes the controller, setting up the behavior for the 'Enter' key in the note title text field.
     * Pressing 'Enter' in the TextField will trigger the 'Create' button action.
     */
    @FXML
    public void initialize() {
        // Pressing 'Enter' in the TextField triggers the Create button
        noteName.setOnAction(event -> create.fire());

        // Ensure the ESC key closes the popup
        Platform.runLater(() -> {
            Stage stage = (Stage) noteName.getScene().getWindow();
            stage.getScene().addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                if (event.getCode() == KeyCode.ESCAPE) {
                    stage.close(); // Close the stage when ESC is pressed
                }
            });
        });

    }

    public void onSaveNote(ActionEvent actionEvent) {

    }
}
