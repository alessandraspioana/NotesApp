package server.api;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
//import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.awt.*;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextArea;
import javafx.scene.control.Button;


public class BasicNoteApp extends Application {
    private String backendUrl = "http://localhost:8080/api/notes";

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Basic Note Saver");

        // UI Elements
        Label titleLabel = new Label("Title:");
        TextField titleField = new TextField();
        Label contentLabel = new Label("Content:");
        TextArea contentArea = new TextArea();
        Button saveButton = new Button("Save Note");
        Label statusLabel = new Label();

        // Layout
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(15));
        layout.getChildren().addAll(titleLabel, titleField, contentLabel, contentArea, saveButton, statusLabel);


        // Save button action
        saveButton.setOnAction(event -> {
            String title = titleField.getText();
            String content = contentArea.getText();

            if (title.isEmpty()) {
                statusLabel.setText("Title cannot be empty.");
                return;
            }

            boolean success = saveNoteToBackend(title, content);

            if (success) {
                statusLabel.setText("Note saved successfully!");
                titleField.clear();
                contentArea.clear();
            } else {
                statusLabel.setText("Failed to save the note.");
            }
        });

        // Scene
        Scene scene = new Scene(layout, 400, 300);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Sends a BasicNote to the backend.
     *
     * @param title   The title of the note.
     * @param content The content of the note.
     * @return true if the note was saved successfully, false otherwise.
     */
    boolean saveNoteToBackend(String title, String content) {
        try {
            String jsonPayload = "{ \"title\": \"" + title + "\", \"content\": \"" + content + "\" }";

            // Define the backend API URL
            URL url = new URL(this.backendUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            // Set the HTTP method and headers
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);

            // Log the JSON payload
            System.out.println("Sending JSON Payload: " + jsonPayload);

            // Send the JSON payload
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonPayload.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            // Get the response from the server
            int responseCode = connection.getResponseCode();
            System.out.println("Response Code: " + responseCode);

            // Log the server response
            if (responseCode == HttpURLConnection.HTTP_OK) {
                System.out.println("Note saved successfully!");
                return true;
            } else {
                System.out.println("Failed to save note. Response Code: " + responseCode);
                System.out.println(connection.getResponseMessage());
                return false;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static String escapeJson(String input) {
        if (input == null) {
            return null;
        }
        return input.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }



    /**
     * Sets the backend URL for the application.
     *
     * @param url The new backend URL.
     */
    public void setBackendUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("Backend URL cannot be null or empty.");
        }
        this.backendUrl = url;
    }

    /**
     * Gets the current backend URL.
     *
     * @return The backend URL.
     */
    public String getBackendUrl() {
        return backendUrl;
    }
}


