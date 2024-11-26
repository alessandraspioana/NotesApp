package client.scenes;


import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

/**
 * this sets up the text area and label for now
 * (in general it will set up all the objects in the scene)
 * and it contains the click method that takes the text from the text area
 * and puts it into the label
 */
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
