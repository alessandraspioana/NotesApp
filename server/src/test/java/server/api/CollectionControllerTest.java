package server.api;

import commons.BasicNote;
import commons.Collection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import server.database.CollectionRepository;
import server.database.NoteRepository;

import java.util.*;


import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class CollectionControllerTest {

    @Mock
    private CollectionRepository collectionRepo;

    @Mock
    private NoteRepository noteRepo;

    @InjectMocks
    private CollectionsController collectionsController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAllTest() throws Exception {
        List<Collection> list = new ArrayList<>();
        list.add(new Collection("A"));
        list.add(new Collection("B"));
        list.add(new Collection("C"));

        when(collectionRepo.findAll()).thenReturn(list);

        List<Collection> result = collectionsController.getCollections();
        assertEquals(3, result.size());
        verify(collectionRepo, times(1)).findAll();
    }

    @Test
    void createTest() {
        Collection c = new Collection("A");
        when(collectionRepo.save(c)).thenReturn(c);
        ResponseEntity<Collection> response = collectionsController.createCollection(c);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(c, response.getBody());
        verify(collectionRepo, times(1)).save(c);
    }

    @Test
    void updateTest() {
        Collection co = new Collection("A");
        co.setID(1L);
        Collection cn = new Collection("B");
        cn.setID(1L);

        when(collectionRepo.findById(1L)).thenReturn(Optional.of(co));
        when(collectionRepo.save(co)).thenReturn(co);
        when(collectionRepo.save(cn)).thenReturn(cn);

        ResponseEntity<Collection> response = collectionsController.updateName(cn);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(cn, response.getBody());
    }

    @Test
    void updateNonexistentCollectionTest() {
        Collection c = new Collection("A");
        c.setTitle("B");
        c.setID(5L);
        when(collectionRepo.findById(1L)).thenReturn(Optional.empty());

        ResponseEntity<Collection> response = collectionsController.updateName(c);
        assertEquals(404, response.getStatusCodeValue());
    }

    @Test
    void statusFoundTest() {
        when(collectionRepo.findByTitle("A")).thenReturn(new Collection("A"));
        when(collectionRepo.findByTitle("B")).thenReturn(null);

        ResponseEntity<String> response = collectionsController.checksStatus("A");
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Name already used for another collection", response.getBody());
    }

    @Test
    void statusBotFoundTest() {
        when(collectionRepo.findByTitle("A")).thenReturn(new Collection("A"));
        when(collectionRepo.findByTitle("B")).thenReturn(null);

        ResponseEntity<String> response = collectionsController.checksStatus("B");
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Name available", response.getBody());
    }

    @Test
    void getDefaultCollectionTest() {
        // basic get default test
        Collection c1 = new Collection(1L, "A");
        c1.isDefault = true;
        Collection c2 = new Collection(2L, "B");
        Collection c3 = new Collection(3L, "C");
        List<Collection> collList = new ArrayList<>();
        collList.add(c1);
        collList.add(c2);
        collList.add(c3);
        when(collectionRepo.findAll()).thenReturn(collList);
        when(collectionRepo.save(c1)).thenReturn(c1);

        ResponseEntity<Collection> res = collectionsController.getDefault();
        assertEquals(200, res.getStatusCodeValue());
        assertEquals(c1, res.getBody());
    }

    @Test
    void setDefaultCollectionTest() {
        // basic set test
        Collection c0 = new Collection(1L, "A");
        Collection c1 = new Collection(1L, "A");
        c1.isDefault = true;
        Collection c2 = new Collection(2L, "B");
        Collection c3 = new Collection(3L, "C");
        List<Collection> collList = new ArrayList<>();
        collList.add(c0);
        collList.add(c2);
        collList.add(c3);
        when(collectionRepo.findAll()).thenReturn(collList);
        when(collectionRepo.save(c0)).thenReturn(c0);
        when(collectionRepo.save(c1)).thenReturn(c1);

        ResponseEntity<Collection> res = collectionsController.setDefault(c1);
        assertEquals(200, res.getStatusCodeValue());
        verify(collectionRepo, times(1)).findAll();
        verify(collectionRepo, times(1)).save(c1);
        assertEquals(c1, res.getBody());
    }

    @Test
    void setDefaultCollectionTestWithUnsetting() {
        // check if setting a collection to default unsets the previous default
        Collection c0 = new Collection(1L, "A");
        Collection c1 = new Collection(1L, "A");
        c1.isDefault = true;
        Collection c2 = new Collection(2L, "B");
        c2.isDefault = true;
        Collection c22 = new Collection(2L, "B");
        Collection c3 = new Collection(3L, "C");
        List<Collection> collList = new ArrayList<>();
        collList.add(c0);
        collList.add(c2);
        collList.add(c3);
        when(collectionRepo.findAll()).thenReturn(collList);
        when(collectionRepo.save(c0)).thenReturn(c0);
        when(collectionRepo.save(c1)).thenReturn(c1);
        when(collectionRepo.save(c22)).thenReturn(c22);
        when(collectionRepo.save(c2)).thenReturn(c2);

        ResponseEntity<Collection> res = collectionsController.setDefault(c1);
        assertEquals(200, res.getStatusCodeValue());
        verify(collectionRepo, times(1)).findAll();
        verify(collectionRepo, times(1)).save(c1);
        verify(collectionRepo, times(1)).save(c22);
        assertEquals(c1, res.getBody());
    }

    @Test
    void deleteCollection_shouldReturnNoContent_whenCollectionHasNoNotes() {
        // Mock a collection
        Collection collection = new Collection();
        collection.setID(1L);
        collection.setTitle("Test Collection");

        // Mock repository behavior: No notes associated with the collection
        when(noteRepo.findByCollection(collection)).thenReturn(Collections.emptyList());

        // Call the controller method
        ResponseEntity<Void> response = collectionsController.deleteCollection(collection);

        // Assertions
        assertThat(response.getStatusCodeValue()).isEqualTo(204); // No Content

        // Verify that the collectionRepo.delete method was called
        verify(collectionRepo, times(1)).delete(collection);
    }

    @Test
    void deleteCollection_shouldReturnBadRequest_whenCollectionHasNotes() {
        // Mock a collection
        Collection collection = new Collection();
        collection.setID(1L);
        collection.setTitle("Test Collection");

        // Mock repository behavior: Notes are associated with the collection
        BasicNote note = new BasicNote();
        note.setId(101L);
        note.setTitle("Note 1");
        List<BasicNote> notes = Collections.singletonList(note);
        when(noteRepo.findByCollection(collection)).thenReturn(notes);

        // Call the controller method
        ResponseEntity<Void> response = collectionsController.deleteCollection(collection);

        // Assertions
        assertThat(response.getStatusCodeValue()).isEqualTo(400); // Bad Request

        // Verify that the collectionRepo.delete method was NOT called
        verify(collectionRepo, never()).delete(collection);
    }


    // Tests for @DeleteMapping("/collections/{id}")
    @Test
    void deleteCollectionByID_shouldReturnNoContent_whenCollectionDeleted() {
        Long collectionId = 1L;
        Collection collection = new Collection();
        collection.setID(collectionId);

        when(collectionRepo.findById(collectionId)).thenReturn(Optional.of(collection));
        when(noteRepo.findByCollection(collection)).thenReturn(List.of());

        ResponseEntity<Void> response = collectionsController.deleteCollectionByID(collectionId);

        assertThat(response.getStatusCodeValue()).isEqualTo(204);
        verify(collectionRepo).delete(collection);
    }

    @Test
    void deleteCollectionByID_shouldReturnNotFound_whenCollectionNotFound() {
        Long collectionId = 1L;

        when(collectionRepo.findById(collectionId)).thenReturn(Optional.empty());

        ResponseEntity<Void> response = collectionsController.deleteCollectionByID(collectionId);

        assertThat(response.getStatusCodeValue()).isEqualTo(404);
        verify(collectionRepo, never()).delete(any());
    }

    @Test
    void deleteCollectionByID_shouldReturnBadRequest_whenCollectionHasNotes() {
        Long collectionId = 1L;
        Collection collection = new Collection();
        collection.setID(collectionId);

        when(collectionRepo.findById(collectionId)).thenReturn(Optional.of(collection));
        when(noteRepo.findByCollection(collection)).thenReturn(Arrays.asList(new BasicNote()));

        ResponseEntity<Void> response = collectionsController.deleteCollectionByID(collectionId);

        assertThat(response.getStatusCodeValue()).isEqualTo(400);
        verify(collectionRepo, never()).delete(any());
    }

    @Test
    void deleteCollectionByID_shouldReturnBadRequest_whenNotesExistInCollection() {
        Long collectionId = 1L;

        // Mock an existing collection
        Collection collection = new Collection();
        collection.setID(collectionId);
        collection.setTitle("Test Collection");

        // Mock notes associated with the collection
        BasicNote note1 = new BasicNote();
        note1.setId(101L);
        note1.setTitle("Note 1");
        List<BasicNote> notes = Arrays.asList(note1);

        // Mock repository behavior
        when(collectionRepo.findById(collectionId)).thenReturn(Optional.of(collection));
        when(noteRepo.findByCollection(collection)).thenReturn(notes); // Notes exist in the collection

        // Call the controller method
        ResponseEntity<Void> response = collectionsController.deleteCollectionByID(collectionId);

        // Assertions
        assertThat(response.getStatusCodeValue()).isEqualTo(400); // Ensure status is 400 (Bad Request)

        // Verify that delete was NOT called since deletion is blocked
        verify(collectionRepo, never()).delete(collection);
    }


    @Test
    void getNotesByCollection_shouldReturnNotes_whenCollectionExists() {
        Long collectionId = 1L;
        Collection collection = new Collection();
        collection.setID(collectionId);

        // Create mock notes
        BasicNote note1 = new BasicNote();
        note1.setId(101L);
        note1.setTitle("Note 1");
        BasicNote note2 = new BasicNote();
        note2.setId(102L);
        note2.setTitle("Note 2");

        List<BasicNote> notes = Arrays.asList(note1, note2);

        // Mock repository behavior
        when(collectionRepo.findById(collectionId)).thenReturn(Optional.of(collection));
        when(noteRepo.findByCollection(collection)).thenReturn(notes);

        ResponseEntity<List<BasicNote>> response = collectionsController.getNotesByCollection(collectionId);

        // Assertions
        assertThat(response.getStatusCodeValue()).isEqualTo(200); // Verify the status code is 200
        assertThat(response.getBody()).isNotNull();              // Verify the body is not null
        assertThat(response.getBody()).hasSize(2);              // Check the size of the list
        assertThat(response.getBody().get(0).getTitle()).isEqualTo("Note 1"); // Verify the first note
        assertThat(response.getBody().get(1).getTitle()).isEqualTo("Note 2"); // Verify the second note
    }

    @Test
    void getNotesByCollection_shouldReturnNotFound_whenCollectionDoesNotExist() {
        Long collectionId = 1L;

        when(collectionRepo.findById(collectionId)).thenReturn(Optional.empty());

        ResponseEntity<List<BasicNote>> response = collectionsController.getNotesByCollection(collectionId);

        assertThat(response.getStatusCodeValue()).isEqualTo(404);
    }

    // Tests for @GetMapping("/notes")
    @Test
    void getAllNotes_shouldReturnAllNotes() {
        BasicNote note1 = new BasicNote();
        BasicNote note2 = new BasicNote();
        List<BasicNote> notes = Arrays.asList(note1, note2);

        when(noteRepo.findAll()).thenReturn(notes);

        ResponseEntity<List<BasicNote>> response = collectionsController.getAllNotes();

        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        assertThat(response.getBody()).hasSize(2);
    }

    // Tests for @PutMapping("/collections/{id}/title")
    @Test
    void updateCollectionTitle_shouldUpdateTitle_whenCollectionExists() {
        Long collectionId = 1L;
        Collection existingCollection = new Collection();
        existingCollection.setID(collectionId);
        existingCollection.setTitle("Old Title");

        Collection updatedCollection = new Collection();
        updatedCollection.setTitle("New Title");

        when(collectionRepo.findById(collectionId)).thenReturn(Optional.of(existingCollection));
        when(collectionRepo.save(existingCollection)).thenReturn(existingCollection);

        ResponseEntity<Collection> response = collectionsController.updateCollectionTitle(collectionId, updatedCollection);

        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        assertThat(response.getBody().getTitle()).isEqualTo("New Title");
        verify(collectionRepo).save(existingCollection);
    }

    @Test
    void updateCollectionTitle_shouldReturnNotFound_whenCollectionDoesNotExist() {
        Long collectionId = 1L;
        Collection updatedCollection = new Collection();
        updatedCollection.setTitle("New Title");

        when(collectionRepo.findById(collectionId)).thenReturn(Optional.empty());

        ResponseEntity<Collection> response = collectionsController.updateCollectionTitle(collectionId, updatedCollection);

        assertThat(response.getStatusCodeValue()).isEqualTo(404);
    }

    @Test
    void updateCollectionTitle_shouldNotUpdate_whenTitleIsNullOrEmpty() {
        Long collectionId = 1L;

        // Mock existing collection
        Collection existingCollection = new Collection();
        existingCollection.setID(collectionId);
        existingCollection.setTitle("Old Title");

        // Mock updated collection with empty title
        Collection updatedCollection = new Collection();
        updatedCollection.setTitle(""); // Empty title

        // Mock repository behavior
        when(collectionRepo.findById(collectionId)).thenReturn(Optional.of(existingCollection));
        when(collectionRepo.save(existingCollection)).thenReturn(existingCollection); // Ensure save() returns the original collection

        // Call the controller method
        ResponseEntity<Collection> response = collectionsController.updateCollectionTitle(collectionId, updatedCollection);

        // Assertions
        assertThat(response.getStatusCodeValue()).isEqualTo(200); // Ensure status is 200
        assertThat(response.getBody()).isNotNull(); // Ensure body is not null
        assertThat(response.getBody().getTitle()).isEqualTo("Old Title"); // Ensure title remains unchanged

        // Verify save() was called
        verify(collectionRepo).save(existingCollection);
    }

}

