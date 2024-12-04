package client.services;

/*
NoteService is for connecting frontend with backend
 */

import com.fasterxml.jackson.databind.ObjectMapper;
import commons.BasicNote;
import jakarta.inject.Singleton;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

@Singleton
public class NoteService {

    private static final String Base_URL = "http://localhost:8080/api/notes";
    private final HttpClient httpClient = HttpClient.newHttpClient();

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

}
