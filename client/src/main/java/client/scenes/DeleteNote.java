package client.scenes;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class DeleteNote {

    public boolean deletionConfirmed = false;

    @FXML
    private Label confirmationLabel;

    @FXML
    private Button cancelButton;

    @FXML
    private Button deleteButton;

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

        // Close the confirmation window
        Stage stage = (Stage) deleteButton.getScene().getWindow();
        stage.close();

        // Notify the main controller to handle deletion
        // You could use a callback or pass the necessary logic through constructor injection
    }

    @FXML
    private void initialize(){
        confirmationLabel.setWrapText(true);

    }

}