package client.scenes;

import commons.BasicNote;
import commons.Collection;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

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

    /**
     * Sets the reference to the main NotesCtrl controller.
     *
     * @param notesCtrl the main controller
     */
    public void setNotesCtrl(NotesCtrl notesCtrl) {
        this.notesCtrl = notesCtrl;
    }

    /**
     * Initializes the controller, setting up the behavior for the 'Enter' key in the note title text field.
     * Pressing 'Enter' in the TextField will trigger the 'Create' button action.
     */
    @FXML
    public void initialize() {
        collectionsList.setItems(FXCollections.observableArrayList());
    }

    @FXML
    private void createNewCollection() {
        // Get inputs from text fields
        String collectionTitle = title.getText();
        String collectionServer = server.getText();
        String collectionName = collection.getText();

        // Validate input
        if (collectionTitle == null || collectionTitle.isEmpty() ||
                collectionServer == null || collectionServer.isEmpty() ||
                collectionName == null || collectionName.isEmpty()) {
            status.setText("All fields must be filled out.");
            status.setVisible(true);
            status.setWrapText(true);
            return;
        }

        // Check for duplicate titles
        if (notesCtrl != null && notesCtrl.isCollectionTitleDuplicate(collectionTitle)) {
            // Show a warning for duplicate titles
            status.setText("Collection title already exists. Please choose a unique title.");
            status.setVisible(true);
            status.setWrapText(true);
            return;
        }

        // Check for valid server
        if (notesCtrl != null && !collectionServer.contains("http://localhost:8080/api/collection")) {
            // Show a warning for duplicate titles
            status.setText("Server does not exist");
            status.setVisible(true);
            status.setWrapText(true);
            return;
        }

        status.setVisible(false);

        // Create a new Collection object
        Collection newCollection = new Collection();
        newCollection.setTitle(collectionTitle);

        // Add to the ListView in the pop-up
        collectionsList.getItems().add(new Collection(collectionTitle));

        if (!newCollection.getTitle().isEmpty()) {
            // Add the new note to the list in NotesCtrl
            notesCtrl.addCollectionToList(newCollection, collectionName);
        }

        // Update status
        status.setText("Collection created: " + collectionTitle);

        notesCtrl.addCollectionToComboBox(newCollection);

    }

    public void deleteCollection() {
        // Get the selected collection from the ListView
        Collection selectedCollection = collectionsList.getSelectionModel().getSelectedItem();

        if (selectedCollection != null) {
            try {
                // Call the service to delete the collection
                notesCtrl.deleteCollectionFromList(selectedCollection);

                // Remove the collection from the ListView
                notesCtrl.deleteCollectionFromComboBox(selectedCollection);

            } catch (Exception e) {
                // Handle any errors during deletion
                notesCtrl.showErrorPopup("Delete Error", "Failed to delete the collection: " + e.getMessage());
            }
        } else {
            // Show error message if no collection is selected
            notesCtrl.showErrorPopup("Delete Error", "Please select a collection to delete.");
        }
    }



}
