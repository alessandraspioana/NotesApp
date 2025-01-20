package client.services;

/*
NoteService is for connecting frontend with backend
 */

import com.fasterxml.jackson.databind.ObjectMapper;
import commons.BasicNote;
import commons.Collection;
import jakarta.inject.Singleton;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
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
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private Session webSocketSession;
    private final ObservableList<BasicNote> observableNotes = FXCollections.observableArrayList();
    private static final String WEBSOCKET_URL = "ws://localhost:8080/notes";

    // for parsing json data
    private final ObjectMapper objectMapper = new ObjectMapper();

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
        Pattern tagPattern = Pattern.compile("#(\\w+)");
        Matcher tagMatcher = tagPattern.matcher(note.getContent());
        Set<String> tags = new HashSet<>();
        while (tagMatcher.find()) {
            tags.add(tagMatcher.group(1));
        }
        note.setTags(tags);

        //Extract references
        Pattern referencePattern = Pattern.compile("\\[\\[(.*?)\\]\\]");
        Matcher referenceMatcher = referencePattern.matcher(note.getContent());
        Set<String> references = new HashSet<>();
        while (referenceMatcher.find()) {
            references.add(referenceMatcher.group(1));
        }
        note.setReferences(references);
    }


    //TODO Collection client-server connection

    // create a new collection
    public Collection createCollection(Collection collection) throws Exception {

        if (collection == null) {
            throw new IllegalArgumentException("Collection cannot be null");
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Collection_URL + "/createCollection" + collection.getID()))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(collection)))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if(response.statusCode() == 200){
            return objectMapper.readValue(response.body(), Collection.class);
        }else{
            throw new RuntimeException("failed to create collection: " + response.statusCode());
        }
    }

    //delete a collection
    public void deleteCollection(Collection collection) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Collection_URL + "/deleteCollection" + collection.getID()))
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

}
