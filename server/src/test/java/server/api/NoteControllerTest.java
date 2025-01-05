//package server.api;
//
//import commons.BasicNote;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//import org.springframework.http.ResponseEntity;
//import server.database.NoteRepository;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Optional;
//import java.util.Random;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.*;
//
//class NoteControllerTest {
//
//    @Mock
//    private Random random;
//
//    @Mock
//    private NoteRepository repo;
//
//    @InjectMocks
//    private NoteController noteController;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//    }
//
//    @Test
//    void testGetAll() {
//        List<BasicNote> notes = new ArrayList<>();
//        notes.add(new BasicNote("Title 1"));
//        notes.get(0).setContent("Content 1");
//        notes.add(new BasicNote("Title 2"));
//        notes.get(1).setContent("Content 2");
//
//        when(repo.findAll()).thenReturn(notes);
//
//        List<BasicNote> result = noteController.getAll();
//        assertEquals(2, result.size());
//        verify(repo, times(1)).findAll();
//    }
//
//    @Test
//    void testGetById_Found() {
//        BasicNote note = new BasicNote("Title");
//        note.setContent("Content");
//        when(repo.existsById(1L)).thenReturn(true);
//        when(repo.findById(1L)).thenReturn(Optional.of(note));
//
//        ResponseEntity<BasicNote> response = noteController.getById(1L);
//        assertEquals(200, response.getStatusCodeValue());
//        assertEquals(note, response.getBody());
//        verify(repo, times(1)).findById(1L);
//    }
//
//    @Test
//    void testGetById_NotFound() {
//        when(repo.existsById(1L)).thenReturn(false);
//
//        ResponseEntity<BasicNote> response = noteController.getById(1L);
//        assertEquals(400, response.getStatusCodeValue());
//        verify(repo, never()).findById(anyLong());
//    }
//
//    @Test
//    void testAdd_ValidNote() {
//        BasicNote note = new BasicNote("Title");
//        note.setContent("Content");
//        when(repo.save(note)).thenReturn(note);
//
//        ResponseEntity<BasicNote> response = noteController.add(note);
//        assertEquals(200, response.getStatusCodeValue());
//        assertEquals(note, response.getBody());
//        verify(repo, times(1)).save(note);
//    }
//
//    @Test
//    void testAdd_InvalidNote() {
//        BasicNote note = new BasicNote("");
//
//        ResponseEntity<BasicNote> response = noteController.add(note);
//        assertEquals(400, response.getStatusCodeValue());
//        verify(repo, never()).save(any());
//    }
//
//    @Test
//    void testGetRandom_NoteExists() {
//        List<BasicNote> notes = new ArrayList<>();
//        notes.add(new BasicNote("Title 1"));
//        notes.get(0).setContent("Content 1");
//        when(repo.findAll()).thenReturn(notes);
//        when(random.nextInt(notes.size())).thenReturn(0);
//
//        ResponseEntity<BasicNote> response = noteController.getRandom();
//        assertEquals(200, response.getStatusCodeValue());
//        assertEquals(notes.get(0), response.getBody());
//    }
//
//    @Test
//    void testGetRandom_NoNotes() {
//        when(repo.findAll()).thenReturn(new ArrayList<>());
//
//        ResponseEntity<BasicNote> response = noteController.getRandom();
//        assertEquals(204, response.getStatusCodeValue());
//    }
//
//    @Test
//    void testDeleteById_Found() {
//        when(repo.existsById(1L)).thenReturn(true);
//
//        ResponseEntity<Void> response = noteController.deleteById(1L);
//        assertEquals(204, response.getStatusCodeValue());
//        verify(repo, times(1)).deleteById(1L);
//    }
//
//    @Test
//    void testDeleteById_NotFound() {
//        when(repo.existsById(1L)).thenReturn(false);
//
//        ResponseEntity<Void> response = noteController.deleteById(1L);
//        assertEquals(404, response.getStatusCodeValue());
//        verify(repo, never()).deleteById(anyLong());
//    }
//
//    @Test
//    void testUpdateNote_Found() {
//        BasicNote existingNote = new BasicNote("Old Title");
//        existingNote.setContent("Old Content");
//        existingNote.id = 1L;
//        BasicNote updatedNote = new BasicNote("New Title");
//        updatedNote.setContent("New Content");
//        updatedNote.id = 1L;
//
//        when(repo.findById(1L)).thenReturn(Optional.of(existingNote));
//        when(repo.save(existingNote)).thenReturn(existingNote);
//        when(repo.save(updatedNote)).thenReturn(updatedNote);
//
//        ResponseEntity<BasicNote> response = noteController.updateNote(1L, updatedNote);
//        assertEquals(200, response.getStatusCodeValue());
//        assertEquals(updatedNote, response.getBody());
//    }
//
//    @Test
//    void testUpdateNote_NotFound() {
//        BasicNote updatedNote = new BasicNote("New Title");
//        updatedNote.setContent("New Content");
//        when(repo.findById(1L)).thenReturn(Optional.empty());
//
//        ResponseEntity<BasicNote> response = noteController.updateNote(1L, updatedNote);
//        assertEquals(404, response.getStatusCodeValue());
//    }
//
//    @Test
//    void testSearchNotes_ValidQuery() {
//        List<BasicNote> notes = new ArrayList<>();
//        notes.add(new BasicNote("Title 1"));
//        notes.get(0).setContent("Content 1");
//        notes.add(new BasicNote("Title 2"));
//        notes.get(1).setContent("Content 2");
//
//        when(repo.findAll()).thenReturn(notes);
//
//        ResponseEntity<List<BasicNote>> response = noteController.searchNotes("Title");
//        assertEquals(200, response.getStatusCodeValue());
//        assertEquals(2, response.getBody().size());
//    }
//
//    @Test
//    void testSearchNotes_InvalidQuery() {
//        ResponseEntity<List<BasicNote>> response = noteController.searchNotes("");
//        assertEquals(400, response.getStatusCodeValue());
//    }
//
//    @Test
//    void testChangeNoteTitle_Found() {
//        BasicNote existingNote = new BasicNote("Old Title");
//        existingNote.setContent("Content");
//        String newTitle = "New Title";
//
//        when(repo.findById(1L)).thenReturn(Optional.of(existingNote));
//        when(repo.save(existingNote)).thenReturn(existingNote);
//
//        ResponseEntity<BasicNote> response = noteController.changeNoteTitle(1L, newTitle);
//        assertEquals(200, response.getStatusCodeValue());
//        assertEquals(newTitle, response.getBody().getTitle());
//    }
//
//    @Test
//    void testChangeNoteTitle_NotFound() {
//        when(repo.findById(1L)).thenReturn(Optional.empty());
//
//        ResponseEntity<BasicNote> response = noteController.changeNoteTitle(1L, "New Title");
//        assertEquals(404, response.getStatusCodeValue());
//    }
//
//    @Test
//    void testChangeNoteTitle_InvalidTitle() {
//        ResponseEntity<BasicNote> response = noteController.changeNoteTitle(1L, "");
//        assertEquals(400, response.getStatusCodeValue());
//    }
//}
