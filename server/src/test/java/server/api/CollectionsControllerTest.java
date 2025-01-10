package server.api;

import commons.Collection;
import commons.BasicNote;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.FluentQuery;
import org.springframework.http.ResponseEntity;
import server.database.CollectionRepository;
import server.database.NoteRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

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

//    @Test
//    public void testUpdateCollectionSuccessfully() {
//        Collection collection = new Collection();
//        collection.setName("Old Name");
//        collectionRepo.save(collection);
//
//        Collection updatedCollection = new Collection();
//        updatedCollection.setID(collection.getID());
//        updatedCollection.setName("Updated Name");
//
//        ResponseEntity<Collection> response = collectionsController.updateName(updatedCollection);
//
//        assertEquals(200, response.getStatusCodeValue(), "Updating a collection should return status 200.");
//        assertNotNull(response.getBody(), "The response body should not be null.");
//        assertEquals("Updated Name", response.getBody().getName(), "The collection name should be updated.");
//    }

    @Test
    public void testUpdateCollectionFailsForNonExistentID() {
        Collection updatedCollection = new Collection();
        updatedCollection.setID(999L);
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

//    @Test
//    public void testDeleteCollectionFailsIfNotesExist() {
//        Collection collection = new Collection();
//        collection.setName("Collection with Notes");
//        collectionRepo.save(collection);
//
//        // Simulate a note associated with the collection
//        BasicNote note = new BasicNote();
//        note.setCollection(collection);
//        noteRepo.save(note);
//
//        ResponseEntity<Void> response = collectionsController.deleteCollection(collection);
//
//        assertEquals(400, response.getStatusCodeValue(), "Deleting a collection with associated notes should return status 400.");
//    }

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
    public <S extends Collection> List<S> saveAll(Iterable<S> entities) {
        return List.of();
    }

    @Override
    public Optional<Collection> findById(Long aLong) {
        return Optional.empty();
    }

    @Override
    public Collection findByTitle(String title) {
        return null;
    }

    @Override
    public boolean existsById(Long aLong) {
        return false;
    }

    @Override
    public List<Collection> findAll() {
        return new ArrayList<>(collections);
    }

    @Override
    public List<Collection> findAllById(Iterable<Long> longs) {
        return List.of();
    }

    @Override
    public long count() {
        return 0;
    }

    @Override
    public void deleteById(Long aLong) {

    }

    @Override
    public Optional<Collection> findById(long id) {
        return collections.stream().filter(c -> c.getID() == id).findFirst();
    }

    @Override
    public Collection save(Collection collection) {
        if (collection.getID() == null || collection.getID() == 0) {
            collection.setID(idCounter++);
        } else {
            collections.removeIf(c -> c.getID().equals(collection.getID()));
        }
        collections.add(collection);
        return collection;
    }

    @Override
    public void delete(Collection collection) {
        collections.removeIf(c -> c.getID().equals(collection.getID()));
    }

    @Override
    public void deleteAllById(Iterable<? extends Long> longs) {

    }

    @Override
    public void deleteAll(Iterable<? extends Collection> entities) {

    }

    @Override
    public void deleteAll() {

    }

    @Override
    public boolean existsById(long id) {
        return collections.stream().anyMatch(c -> c.getID() == id);
    }

    @Override
    public void flush() {

    }

    @Override
    public <S extends Collection> S saveAndFlush(S entity) {
        return null;
    }

    @Override
    public <S extends Collection> List<S> saveAllAndFlush(Iterable<S> entities) {
        return List.of();
    }

    @Override
    public void deleteAllInBatch(Iterable<Collection> entities) {

    }

    @Override
    public void deleteAllByIdInBatch(Iterable<Long> longs) {

    }

    @Override
    public void deleteAllInBatch() {

    }

    @Override
    public Collection getOne(Long aLong) {
        return null;
    }

    @Override
    public Collection getById(Long aLong) {
        return null;
    }

    @Override
    public Collection getReferenceById(Long aLong) {
        return null;
    }

    @Override
    public <S extends Collection> Optional<S> findOne(Example<S> example) {
        return Optional.empty();
    }

    @Override
    public <S extends Collection> List<S> findAll(Example<S> example) {
        return List.of();
    }

    @Override
    public <S extends Collection> List<S> findAll(Example<S> example, Sort sort) {
        return List.of();
    }

    @Override
    public <S extends Collection> Page<S> findAll(Example<S> example, Pageable pageable) {
        return null;
    }

    @Override
    public <S extends Collection> long count(Example<S> example) {
        return 0;
    }

    @Override
    public <S extends Collection> boolean exists(Example<S> example) {
        return false;
    }

    @Override
    public <S extends Collection, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) {
        return null;
    }

    @Override
    public List<Collection> findAll(Sort sort) {
        return List.of();
    }

    @Override
    public Page<Collection> findAll(Pageable pageable) {
        return null;
    }
}

/**
 * Simple in-memory implementation of NoteRepository for testing purposes.
 */
class InMemoryNoteRepository implements NoteRepository {

    private final List<BasicNote> notes = new ArrayList<>();

    @Override
    public <S extends BasicNote> List<S> saveAll(Iterable<S> entities) {
        return List.of();
    }

    @Override
    public Optional<BasicNote> findById(Long aLong) {
        return Optional.empty();
    }

    @Override
    public boolean existsById(Long aLong) {
        return false;
    }

    @Override
    public List<BasicNote> findAll() {
        return new ArrayList<>(notes);
    }

    @Override
    public List<BasicNote> findAllById(Iterable<Long> longs) {
        return List.of();
    }

    @Override
    public long count() {
        return 0;
    }

    @Override
    public void deleteById(Long aLong) {

    }

    @Override
    public List<BasicNote> findByCollection(Collection collection) {
        return notes.stream().filter(note -> collection.equals(note.getCollection())).toList();
    }

    @Override
    public BasicNote save(BasicNote note) {
        notes.add(note);
        return note;
    }

    @Override
    public void delete(BasicNote note) {
        notes.remove(note);
    }

    @Override
    public void deleteAllById(Iterable<? extends Long> longs) {

    }

    @Override
    public void deleteAll(Iterable<? extends BasicNote> entities) {

    }

    @Override
    public void deleteAll() {

    }

    @Override
    public boolean existsById(long id) {
        return notes.stream().anyMatch(note -> note.getId() == id);
    }

    @Override
    public void flush() {

    }

    @Override
    public <S extends BasicNote> S saveAndFlush(S entity) {
        return null;
    }

    @Override
    public <S extends BasicNote> List<S> saveAllAndFlush(Iterable<S> entities) {
        return List.of();
    }

    @Override
    public void deleteAllInBatch(Iterable<BasicNote> entities) {

    }

    @Override
    public void deleteAllByIdInBatch(Iterable<Long> longs) {

    }

    @Override
    public void deleteAllInBatch() {

    }

    @Override
    public BasicNote getOne(Long aLong) {
        return null;
    }

    @Override
    public BasicNote getById(Long aLong) {
        return null;
    }

    @Override
    public BasicNote getReferenceById(Long aLong) {
        return null;
    }

    @Override
    public <S extends BasicNote> Optional<S> findOne(Example<S> example) {
        return Optional.empty();
    }

    @Override
    public <S extends BasicNote> List<S> findAll(Example<S> example) {
        return List.of();
    }

    @Override
    public <S extends BasicNote> List<S> findAll(Example<S> example, Sort sort) {
        return List.of();
    }

    @Override
    public <S extends BasicNote> Page<S> findAll(Example<S> example, Pageable pageable) {
        return null;
    }

    @Override
    public <S extends BasicNote> long count(Example<S> example) {
        return 0;
    }

    @Override
    public <S extends BasicNote> boolean exists(Example<S> example) {
        return false;
    }

    @Override
    public <S extends BasicNote, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) {
        return null;
    }

    @Override
    public List<BasicNote> findAll(Sort sort) {
        return List.of();
    }

    @Override
    public Page<BasicNote> findAll(Pageable pageable) {
        return null;
    }
}
