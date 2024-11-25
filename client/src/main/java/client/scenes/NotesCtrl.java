package client.scenes;


import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

public class NotesCtrl {

    @FXML
    private TextArea textArea;

    @FXML
    private Label label;

    public void click(){
        textArea.textProperty().addListener((observable, oldValue, newValue) -> {
            label.setText(newValue);
        });
    }





}
