package client.services;

/*
NoteService is for connecting frontend with backend
 */

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.ProvidedBy;
import commons.BasicNote;
import commons.Collection;
import commons.FileEntity;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.ProcessingException;

import java.net.ConnectException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.persistence.Basic;
import jakarta.websocket.*;
import javafx.application.Platform;
import javafx.beans.value.ObservableNumberValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.springframework.web.socket.WebSocketMessage;

@Singleton
@ClientEndpoint
public class NoteService {

    private static final String Base_URL = "http://localhost:8080/api/notes";
    private static final String Collection_URL = "http://localhost:8080/api/collection";

    private HttpClient httpClient = HttpClient.newHttpClient();
    private Session webSocketSession;
    private final ObservableList<BasicNote> observableNotes = FXCollections.observableArrayList();
    private static final String WEBSOCKET_URL = "ws://localhost:8080/notes";

    // for parsing json data
    private ObjectMapper objectMapper;

    @Inject
    public NoteService(HttpClient httpClient, ObjectMapper objectMapper) {
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
    }

    //get all notes
    public List<BasicNote> getAllNotes() throws Exception {
        //send the request and get all notes from backend at the address Base_URL
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Base_URL))
                .GET()
                .build();

        //receive the response from backend
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        //parse JSON response into List<BasicNote>, i.e., a java object
        if (response.statusCode() == 200) {
            // transfer JSON String into BasicNote object by using objectMapper
            return objectMapper.readValue(response.body(), objectMapper.getTypeFactory()
                    .constructCollectionType(List.class, BasicNote.class));
        }else{
            throw new RuntimeException("failed to fetch notes: " + response.statusCode());
        }
    }

    // get a note based on id
    public BasicNote getNoteById(long id) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Base_URL + "/" + id))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), BasicNote.class);
        } else if (response.statusCode() == 404) {
            throw new RuntimeException("note not found:" + id);
        } else {
            throw new RuntimeException("failed to fetch note: " + response.statusCode());
        }
    }

    // create a new note
    public BasicNote createNote(BasicNote note) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Base_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(note)))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if(response.statusCode() == 200){
            return objectMapper.readValue(response.body(), BasicNote.class);
        }else{
            throw new RuntimeException("failed to fetch notes: " + response.statusCode());
        }
    }

    //delete a note
    public void deleteNote(BasicNote note) throws Exception {
        for (FileEntity i : note.getFileEntityList()) {
            String encodedFilename = URLEncoder.encode(i.getName(), StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/"+"api/files/" + note.getTitle() + "/data/" + encodedFilename))
                    .DELETE()
                    .build();
            HttpResponse<Void> response = httpClient.send(request, HttpResponse.BodyHandlers.discarding());
            System.out.println(response.statusCode());
        }
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Base_URL + "/" + note.getID()))
                .DELETE()
                .build();

        HttpResponse<Void> response = httpClient.send(request, HttpResponse.BodyHandlers.discarding());
        if (response.statusCode() != 204){
            throw new RuntimeException("failed to delete note: " + response.statusCode());
        }
    }

    //update a note(title, content)
    public BasicNote updateNote(BasicNote updateNote) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Base_URL + "/" + updateNote.getID()))
                .header("Content-Type", "application/json")     //tell the backend that data format is JSON
                .PUT(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(updateNote)))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200){
            return objectMapper.readValue(response.body(), BasicNote.class);
        }else if(response.statusCode() == 404){
            throw new RuntimeException("note not found with ID:" + updateNote.getID());
        }else {
            throw new RuntimeException("failed to update note: " + response.statusCode());
        }
    }

    //modify the title of note
    public BasicNote changeNoteTitleById(long id, String newTitle) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Base_URL + "/" + id + "/title"))
                .header("Content-Type", "application/json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(newTitle)))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200){
            return objectMapper.readValue(response.body(), BasicNote.class);
        } else if (response.statusCode() == 404) {
            throw new RuntimeException("note not found with ID:" + id);
        }else{
            throw new RuntimeException("failed to update note title: " + response.statusCode());
        }
    }

    // search notes by keyword
    public List<BasicNote> searchNotes(String query) throws Exception {
        if (query.isEmpty()) {
            return this.getAllNotes();
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Base_URL + "/search?query=" + query))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if(response.statusCode() == 200){
            return objectMapper.readValue(response.body(),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, BasicNote.class));
        }else{
            throw new RuntimeException("failed to fetch notes: " + response.statusCode());
        }
    }

    //get a random note
    public BasicNote getRandomNote() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Base_URL + "/rnd"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if(response.statusCode() == 200){
            return objectMapper.readValue(response.body(), BasicNote.class);
        } else if (response.statusCode() == 204) {
            throw new RuntimeException("note not available");
        }else{
            throw new RuntimeException("failed to fetch random note: " + response.statusCode());
        }
    }

    /**
     * Update tags and references of the given note based on its content.
     * @param note the note whose tags and references need to be updated
     */
    public void updateTagsAndReferences(BasicNote note) throws Exception {
        if (note == null || note.getContent() == null) return;

        //Extract tags
        Pattern tagPattern = Pattern.compile("#([a-zA-Z][a-zA-Z0-9_]*)");
        Matcher tagMatcher = tagPattern.matcher(note.getContent());
        Set<String> tags = new HashSet<>();
        while (tagMatcher.find()) {
            tags.add(tagMatcher.group(1));
        }
        note.setTags(tags);

        //Extract references
        Pattern referencePattern = Pattern.compile("(?<!\\w)\\[\\[([a-zA-Z0-9_ ]+)\\]\\](?!\\w)");
        Matcher referenceMatcher = referencePattern.matcher(note.getContent());
        Set<String> references = new HashSet<>();
        while (referenceMatcher.find()) {
            references.add(referenceMatcher.group(1).trim());
        }
        note.setReferences(references);
    }

    public Set<String> getAllTags() throws Exception {
        // get all notes
        List<BasicNote> allNotes = getAllNotes();

        // store the unique tag by using Set
        Set<String> allTags = new HashSet<>();

        // go through notes and extract tags
        for (BasicNote note : allNotes) {
            allTags.addAll(note.getTags());
        }
        return allTags;
    }

    //TODO Collection client-server connection

    // Create a new collection
    public Collection createCollection(Collection collection) throws Exception {

        if (collection == null) {
            throw new IllegalArgumentException("Collection cannot be null");
        }

        // Serialize the collection object into JSON
        String collectionJson = objectMapper.writeValueAsString(collection);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Collection_URL + "/collections"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(collectionJson))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        // Check the server's response and handle errors
        if (response.statusCode() == 200) {
            return objectMapper.readValue(response.body(), Collection.class); // Deserialize the created collection
        } else if (response.statusCode() == 400) {
            throw new RuntimeException("Bad request: " + response.body()); // Provide specific server error message
        } else if (response.statusCode() == 409) {
            throw new RuntimeException("Duplicate collection title: " + response.body());
        } else {
            throw new RuntimeException("Failed to create collection. Status code: " + response.statusCode());
        }
    }


    // Fetches the list of collections
    public List<Collection> getAllCollections() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Collection_URL + "/collections"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            // Use objectMapper to deserialize the response into a List<Collection>
            Collection[] collectionArray = objectMapper.readValue(response.body(), Collection[].class);
            return Arrays.asList(collectionArray);
        } else {
            throw new RuntimeException("Failed to fetch collections: " + response.statusCode());
        }
    }

    //delete a collection
    public void deleteCollection(Collection collection) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Collection_URL + "/collections" + collection.getID()))
                .DELETE()
                .build();

        HttpResponse<Void> response = httpClient.send(request, HttpResponse.BodyHandlers.discarding());
        if (response.statusCode() != 204){
            throw new RuntimeException("failed to delete collection: " + response.statusCode());
        }
    }

    public NoteService() {
        initializeWebSocket();
    }
    private void initializeWebSocket() {
        try {
            WebSocketContainer container = ContainerProvider.getWebSocketContainer();
            container.connectToServer(this, new URI(WEBSOCKET_URL));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @OnOpen
    public void onOpen(Session session) {
        System.out.println("WebSocket Connected");
        this.webSocketSession = session;
    }

    @OnMessage
    public void onMessage(String message) {
        try {
            WebSocketMessage wsMessage = objectMapper.readValue(message, WebSocketMessage.class);
            Platform.runLater(() -> handleWebSocketMessage(wsMessage));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void handleWebSocketMessage(WebSocketMessage message) {
        try {
            String messageType = message.getPayload().toString();

            switch (messageType) {
                case "NOTE_CREATED":
                    BasicNote newNote = objectMapper.convertValue(message.getPayload(), BasicNote.class);
                    observableNotes.add(newNote);
                    break;
                case "NOTE_UPDATED":
                    BasicNote updatedNote = objectMapper.convertValue(message.getPayload(), BasicNote.class);
                    int index = findNoteIndex(updatedNote.getID());
                    if(index != -1) observableNotes.set(index, updatedNote);
                    break;
                case "NOTE_DELETED":
                    long noteId = ((Number) message.getPayload()).longValue();
                    observableNotes.removeIf(note -> note.getID() == noteId);
                    break;
                case "NOTES_SYNC":
                    List<BasicNote> notes = objectMapper.convertValue(
                            message.getPayload(),
                            objectMapper.getTypeFactory().constructCollectionType(List.class, BasicNote.class));
                    observableNotes.setAll(notes);
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @OnClose
    public void onClose(Session session, CloseReason reason) {
        System.out.println("WebSocket Closed: " + reason.getReasonPhrase());
        this.webSocketSession = null;

        //It attempts to reconnect after a delay
        new Thread(() -> {
            try{
                Thread.sleep(5000);
                initializeWebSocket();
            } catch(InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        System.err.println("WebSocket Error: " + throwable.getMessage());
    }

    private int findNoteIndex(long id) {
        for(int i = 0; i < observableNotes.size(); i++) {
            if(observableNotes.get(i).getID() == id) {
                return i;
            }
        }
        return -1;
    }

    public ObservableList<BasicNote> getObservableNotes() {
        return observableNotes;
    }

    public void deleteCollectionById(Long collectionId) throws Exception {
        // Ensure the collection ID is valid
        if (collectionId == null || collectionId <= 0) {
            throw new IllegalArgumentException("Invalid collection ID");
        }

        // Build the URI for the delete request using the collection ID
        URI uri = URI.create(Collection_URL + "/collections/" + collectionId);

        // Create and send the DELETE request
        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .DELETE()
                .build();

        // Send the request and handle the response
        HttpResponse<Void> response = httpClient.send(request, HttpResponse.BodyHandlers.discarding());

        // Check if the deletion was successful (HTTP status 204 No Content)
        if (response.statusCode() == 204) {
            // Successfully deleted, no further action needed
            return;
        } else if (response.statusCode() == 400) {
            // If the response is 400, it means there were notes associated with the collection
            throw new RuntimeException("Collection cannot be deleted because it has associated notes.");
        } else if (response.statusCode() == 404) {
            // If the response is 404, the collection was not found
            throw new RuntimeException("Collection not found: " + collectionId);
        } else {
            // For other statuses, throw a runtime exception
            throw new RuntimeException("Failed to delete collection: " + response.statusCode());
        }
    }


    // Get the status of a collection
    public String getCollectionStatus(String name)  throws Exception{
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(Collection_URL + "/collections/status"))
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(name)))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (ProcessingException e) {
            if (e.getCause() instanceof ConnectException) {
                return "Error connecting to server";
            }
        }
        return "Unknown";
    }

    /**
     * Updates the title of an existing collection.
     * <p>
     * This method sends an HTTP PUT request to update the title of a collection with the specified ID.
     * The updated collection is returned if the operation is successful. If the collection ID is invalid,
     * or the title is null or empty, an {@link IllegalArgumentException} is thrown. If the server responds
     * with an error status code, a {@link RuntimeException} is thrown with appropriate error details.
     * </p>
     *
     * @param collection the {@link Collection} object containing the updated title and a valid ID.
     * @return the updated {@link Collection} object as returned by the server.
     * @throws IllegalArgumentException if the collection ID is invalid or the title is null/empty.
     * @throws RuntimeException if the update operation fails due to server-side issues or invalid request.
     */
    public Collection updateCollectionTitle(Collection collection) throws Exception {

        if (collection.getID()<= 0) {
            throw new IllegalArgumentException("Collection ID must be greater than 0");
        }

        if (collection.getTitle() == null || collection.getTitle().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }

        // Create a JSON object with the new title
        String jsonPayload = String.format("{\"title\": \"%s\"}", collection.getTitle());

        // Build the HTTP request to update the collection
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Collection_URL + "/collections/" + collection.getID() + "/title"))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(jsonPayload)) // Use PUT method
                .build();

        // Send the request
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        // Handle the response
        if (response.statusCode() == 200) {
            // Deserialize and return the updated collection
            return objectMapper.readValue(response.body(), Collection.class);
        } else if (response.statusCode() == 400) {
            throw new RuntimeException("Bad request: " + response.body());
        } else if (response.statusCode() == 404) {
            throw new RuntimeException("Collection not found: " + response.body());
        } else {
            throw new RuntimeException("Failed to update collection title. Status code: " + response.statusCode());
        }
    }

    public BasicNote getNoteByTitle(String title) throws Exception {
        List<BasicNote> allNotes = getAllNotes(); // Ensure getAllNotes() is implemented
        for (BasicNote note : allNotes) {
            if (note.getTitle().equals(title)) {
                return note;
            }
        }
        throw new IllegalArgumentException("Note with title '" + title + "' not found");
    }

    public List<BasicNote> getNotesForCollection(String collectionTitle) throws Exception {
        // First, find the collection by title
        Collection collection = getAllCollections().stream()
                .filter(c -> c.getTitle().equals(collectionTitle))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Collection not found: " + collectionTitle));

        // Fetch notes for the collection
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Collection_URL + "/collections/" + collection.getID() + "/notes"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            BasicNote[] notesArray = objectMapper.readValue(response.body(), BasicNote[].class);
            return Arrays.asList(notesArray);
        } else {
            throw new RuntimeException("Failed to fetch notes: " + response.statusCode());
        }
    }

}
