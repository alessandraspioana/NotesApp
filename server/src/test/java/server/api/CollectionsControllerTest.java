package server.api;

import commons.Collection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import server.database.CollectionRepository;
import server.database.NoteRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the CollectionsController class.
 */
public class CollectionsControllerTest {

    private CollectionsController collectionsController;
    private InMemoryCollectionRepository collectionRepo;
    private InMemoryNoteRepository noteRepo;

    @BeforeEach
    public void setUp() {
        collectionRepo = new InMemoryCollectionRepository();
        noteRepo = new InMemoryNoteRepository();
        collectionsController = new CollectionsController(collectionRepo, noteRepo);
    }

    @Test
    public void testGetCollectionsReturnsEmptyListInitially() {
        List<Collection> collections = collectionsController.getCollections();
        assertTrue(collections.isEmpty(), "Initially, the list of collections should be empty.");
    }

    @Test
    public void testCreateCollectionSuccessfully() {
        Collection collection = new Collection();
        collection.setName("Test Collection");

        ResponseEntity<Collection> response = collectionsController.createCollection(collection);

        assertEquals(200, response.getStatusCodeValue(), "Creating a valid collection should return status 200.");
        assertNotNull(response.getBody(), "The response body should not be null.");
        assertEquals("Test Collection", response.getBody().getName(), "The collection name should match the input.");
    }

    @Test
    public void testUpdateCollectionSuccessfully() {
        Collection collection = new Collection();
        collection.setName("Old Name");
        collectionRepo.save(collection);

        Collection updatedCollection = new Collection();
        updatedCollection.setID(collection.getID());
        updatedCollection.setName("Updated Name");

        ResponseEntity<Collection> response = collectionsController.updateName(updatedCollection);

        assertEquals(200, response.getStatusCodeValue(), "Updating a collection should return status 200.");
        assertEquals("Updated Name", response.getBody().getName(), "The collection name should be updated.");
    }

    @Test
    public void testUpdateCollectionFailsForNonExistentID() {
        Collection updatedCollection = new Collection();
        updatedCollection.setID(999);
        updatedCollection.setName("Non-Existent");

        ResponseEntity<Collection> response = collectionsController.updateName(updatedCollection);

        assertEquals(404, response.getStatusCodeValue(), "Updating a non-existent collection should return status 404.");
    }

    @Test
    public void testDeleteCollectionSuccessfully() {
        Collection collection = new Collection();
        collection.setName("Deletable Collection");
        collectionRepo.save(collection);

        ResponseEntity<Void> response = collectionsController.deleteCollection(collection);

        assertEquals(204, response.getStatusCodeValue(), "Deleting a collection with no associated notes should return status 204.");
        assertFalse(collectionRepo.existsById(collection.getID()), "The collection should no longer exist in the repository.");
    }

    @Test
    public void testDeleteCollectionFailsIfNotesExist() {
        Collection collection = new Collection();
        collection.setName("Collection with Notes");
        collectionRepo.save(collection);

        // Simulate a note associated with the collection
        noteRepo.save(new commons.BasicNote().setCollection(collection));

        ResponseEntity<Void> response = collectionsController.deleteCollection(collection);

        assertEquals(400, response.getStatusCodeValue(), "Deleting a collection with associated notes should return status 400.");
    }

    @Test
    public void testGetCollectionsReturnsAllCollections() {
        Collection collection1 = new Collection();
        collection1.setName("Collection 1");
        Collection collection2 = new Collection();
        collection2.setName("Collection 2");

        collectionRepo.save(collection1);
        collectionRepo.save(collection2);

        List<Collection> collections = collectionsController.getCollections();

        assertEquals(2, collections.size(), "The number of collections should match the number saved.");
        assertTrue(collections.contains(collection1), "The result should contain the first collection.");
        assertTrue(collections.contains(collection2), "The result should contain the second collection.");
    }
}

/**
 * Simple in-memory implementation of CollectionRepository for testing purposes.
 */
class InMemoryCollectionRepository implements CollectionRepository {

    private final List<Collection> collections = new ArrayList<>();
    private long idCounter = 1;

    @Override
    public List<Collection> findAll() {
        return new ArrayList<>(collections);
    }

    @Override
    public Optional<Collection> findById(long id) {
        return collections.stream().filter(c -> c.getID() == id).findFirst();
    }

    @Override
    public Collection save(Collection collection) {
        if (collection.getID() == 0) {
            collection.setID(idCounter++);
        } else {
            collections.removeIf(c -> c.getID() == collection.getID());
        }
        collections.add(collection);
        return collection;
    }

    @Override
    public void delete(Collection collection) {
        collections.removeIf(c -> c.getID() == collection.getID());
    }

    @Override
    public boolean existsById(long id) {
        return collections.stream().anyMatch(c -> c.getID() == id);
    }
}

/**
 * Simple in-memory implementation of NoteRepository for testing purposes.
 */
class InMemoryNoteRepository implements NoteRepository {

    private final List<commons.BasicNote> notes = new ArrayList<>();

    @Override
    public List<commons.BasicNote> findAll() {
        return new ArrayList<>(notes);
    }

    @Override
    public List<commons.BasicNote> findByCollection(Collection collection) {
        return notes.stream().filter(note -> collection.equals(note.getCollection())).toList();
    }

    @Override
    public commons.BasicNote save(commons.BasicNote note) {
        notes.add(note);
        return note;
    }

    @Override
    public void delete(commons.BasicNote note) {
        notes.remove(note);
    }

    @Override
    public boolean existsById(long id) {
        return notes.stream().anyMatch(note -> note.getId() == id);
    }
}

