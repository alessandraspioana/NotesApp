package client.scenes;

import commons.BasicNote;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.input.KeyEvent;

import java.util.List;

public class RenameNote {

    @FXML
    private TextField titleField;

    @FXML
    private Label errorLabel;

    private BasicNote note;           // The note to rename
    private Stage stage;              // The current pop-up stage
    private List<BasicNote> allNotes; // List of all notes to check for duplicates

    /**
     * Initializes the controller with the note, stage, and list of all notes.
     * @param note     The note to be renamed
     * @param stage    The stage for the pop-up
     * @param allNotes The list of all existing notes for duplicate validation
     */
    public void initialize(BasicNote note, Stage stage, List<BasicNote> allNotes) {
        this.note = note;
        this.stage = stage;
        this.allNotes = allNotes;

        // Pre-fill the TextField with the current title
        titleField.setText(note.getTitle());

        // Initialize errorLabel visibility and clear any previous error messages
        errorLabel.setVisible(false); // Hide the error label initially
        errorLabel.setText(""); // Clear any existing error messages

        // Add event handler for key press events (Enter to save, Escape to cancel)
        titleField.setOnKeyPressed(this::handleKeyPress);
    }

    /**
     * Handle key presses to detect when the user presses Enter or Escape.
     */
    private void handleKeyPress(KeyEvent event) {
        if (event.getCode().toString().equals("ENTER")) {
            save(); // Call the save method when Enter is pressed
        } else if (event.getCode().toString().equals("ESCAPE")) {
            cancel(); // Call the cancel method when Escape is pressed
        }
    }

    @FXML
    private void save() {
        String newTitle = titleField.getText().trim();

        // Check for empty title
        if (newTitle.isEmpty()) {
            showError("Title cannot be empty.");
            return;
        }

        // Check for duplicate titles
        if (isDuplicateTitle(newTitle)) {
            showError("A note with this title already exists.");
            return;
        }

        // Set the new title for the note and close the window
        note.setTitle(newTitle);
        stage.close();
    }

    @FXML
    private void cancel() {
        // Close the stage without saving
        stage.close();
    }

    /**
     * Check if the new title already exists in the list of notes.
     * @param newTitle The new title to validate
     * @return true if a duplicate title exists, false otherwise
     */
    private boolean isDuplicateTitle(String newTitle) {
        for (BasicNote existingNote : allNotes) {
            // Check if title already exists, and make sure it's not the same note being renamed
            if (existingNote.getTitle().equalsIgnoreCase(newTitle) && existingNote != note) {
                return true;
            }
        }
        return false;
    }

    /**
     * Display the error message and show the error label.
     * @param message The error message to display
     */
    private void showError(String message) {
        errorLabel.setText(message);  // Set the error message
        errorLabel.setVisible(true);  // Make the error label visible
    }
}