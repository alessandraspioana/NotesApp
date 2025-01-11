package client.services;

/*
NoteService is for connecting frontend with backend
 */

import com.fasterxml.jackson.databind.ObjectMapper;
import commons.BasicNote;
import commons.Collection;
import jakarta.inject.Singleton;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.ClientBuilder;
import org.glassfish.jersey.client.ClientConfig;

import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

@Singleton
public class NoteService {

    private static final String Base_URL = "http://localhost:8080/api/notes";
    private static final String Collection_URL = "http://localhost:8080/api/collection";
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

    // create a new collection
    public Collection createCollection(Collection collection) throws Exception {

        if (collection == null) {
            throw new IllegalArgumentException("Collection cannot be null");
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Collection_URL + "/createCollection"))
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


    public List<Collection> getCollections() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(Collection_URL + "/getCollections"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return objectMapper.readValue(response.body(), objectMapper.getTypeFactory().constructCollectionType(List.class, Collection.class));
    }

    public String getCollectionStatus(String name)  throws Exception{
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(Collection_URL + "/check"))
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

}
