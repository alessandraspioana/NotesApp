package client.scenes;

import client.services.NoteService;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

public class DeleteNote {

    public boolean deletionConfirmed = false;

    @FXML
    private Label confirmationLabel;

    @FXML
    private Button cancelButton;

    @FXML
    private Button deleteButton;

    private NotesCtrl notesCtrl;
    private NoteService noteService;

    public void setControllers(NotesCtrl notesCtrl, NoteService noteService) {
        this.notesCtrl = notesCtrl;
        this.noteService = noteService;
    }

    // Action for the Cancel button
    @FXML
    private void onCancel(ActionEvent event) {
        // Close the confirmation window
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }

    // Action for the Delete button
    @FXML
    private void onDelete(ActionEvent event) {
        deletionConfirmed = true;

        notesCtrl.deleteNote();

        // Close the confirmation window
        Stage stage = (Stage) deleteButton.getScene().getWindow();
        stage.close();

        // Notify the main controller to handle deletion
        // You could use a callback or pass the necessary logic through constructor injection
    }

    @FXML
    private void initialize(){
        confirmationLabel.setWrapText(true);

        // Ensure the ESC key closes the popup
        Platform.runLater(() -> {
            Stage stage = (Stage) confirmationLabel.getScene().getWindow();
            stage.getScene().addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                if (event.getCode() == KeyCode.ESCAPE) {
                    stage.close(); // Close the stage when ESC is pressed
                }
            });
        });

        confirmationLabel.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                onDelete(new ActionEvent());
            }
        });

    }

}