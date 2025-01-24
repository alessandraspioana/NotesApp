package server.api;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

import commons.Collection;
import commons.FileEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import commons.BasicNote;
import server.database.FileEntityRepository;
import server.database.NoteRepository;

/**
 * REST controller for managing notes.
 * Provides endpoints for creating, reading, updating, deleting, and searching notes.
 */
@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final Random random;
    private final NoteRepository repo;
    private final FileEntityRepository fileRepo;

    /**
     * Constructor for NoteController.
     *
     * @param random Random instance used for selecting random notes.
     * @param repo NoteRepository instance used for interacting with the note database.
     * @param fileRepo the file repository
     */
    public NoteController(Random random, NoteRepository repo, FileEntityRepository fileRepo) {
        this.random = random;
        this.repo = repo;;
        this.fileRepo = fileRepo;
    }

    /**
     * Retrieves all notes.
     *
     * @return a list of all BasicNote objects.
     */
    @GetMapping(path = { "", "/" })
    public List<BasicNote> getAll() {
        List<BasicNote> notes = repo.findAll();
        for (BasicNote i : notes) {
            i.filterFileContent();
        }
        return notes;
    }

    /**
     * Retrieves notes from a given collection
     *
     * @param c the collection to filter by
     * @return a list of all BasicNote objects.
     */
    @GetMapping("/coll" )
    public List<BasicNote> getByCollection(@RequestBody Collection c) {
        return repo.findByCollection(c);
    }

    /**
     * Retrieves a note by its ID.
     *
     * @param id the ID of the note to retrieve.
     * @return ResponseEntity containing the requested note if found, or a bad request response if not.
     */
    @GetMapping("/{id}")
    public ResponseEntity<BasicNote> getById(@PathVariable("id") long id) {
        if (id < 0 || !repo.existsById(id)) {
            return ResponseEntity.badRequest().build();
        }
        BasicNote note = repo.findById(id).get();
        note.filterFileContent();
        return ResponseEntity.ok(note);
    }

    /**
     * Adds a new note.
     *
     * @param note the BasicNote object to be added.
     * @return ResponseEntity containing the added note if successful, or a bad request response if the note is invalid.
     */
    @PostMapping(path = { "", "/" })
    public ResponseEntity<BasicNote> add(@RequestBody BasicNote note) {
        if (isNullOrEmpty(note.getTitle())) {
            return ResponseEntity.badRequest().build();
        }
        BasicNote saved = repo.save(note);
        saved.filterFileContent();
        return ResponseEntity.ok(saved);
    }

    /**
     * Checks if a string is null or empty.
     *
     * @param s the string to check.
     * @return true if the string is null or empty, false otherwise.
     */
    private static boolean isNullOrEmpty(String s) {
        return s == null || s.isEmpty();
    }

    /**
     * Retrieves a random note.
     *
     * @return ResponseEntity containing a random note if available, or no content response if no notes exist.
     */
    @GetMapping("/rnd")
    public ResponseEntity<BasicNote> getRandom() {
        var notes = repo.findAll();
        if (notes.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        var idx = random.nextInt(notes.size());
        return ResponseEntity.ok(notes.get(idx));
    }

    /**
     * Deletes a note by its ID.
     *
     * @param id the ID of the note to delete.
     * @return ResponseEntity with no content if the deletion was successful, or not found response if the note does not exist.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable("id") long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Updates an existing note by its ID.
     *
     * @param id the ID of the note to update.
     * @param updatedNote the BasicNote object containing updated fields.
     * @return ResponseEntity containing the updated note if successful, or not found response if the note does not exist.
     */
    @PutMapping("/{id}")
    public ResponseEntity<BasicNote> updateNote(@PathVariable("id") long id, @RequestBody BasicNote updatedNote) {
        if (repo.findById(id).isPresent()) {
            List<FileEntity> fl = fileRepo.findByNoteID(id);
            BasicNote saved = repo.save(updatedNote);
            saved.filterFileContent();
            return ResponseEntity.ok(saved);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Searches for notes by title or content.
     *
     * @param query the search query string.
     * @return ResponseEntity containing a list of notes that match the search query, or a bad request response if the query is invalid.
     */
    @GetMapping("/search")
    public ResponseEntity<List<BasicNote>> searchNotes(@RequestParam("query") String query) {
        if (isNullOrEmpty(query)) {
            return ResponseEntity.badRequest().build();
        }
        List<BasicNote> result = repo.findAll().stream()
                .filter(note -> note.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                        note.getContent().toLowerCase().contains(query.toLowerCase()))
                .map( note -> {note.filterFileContent(); return note;})
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    /**
     * Changes the title of a note by its ID.
     *
     * @param id the ID of the note to update.
     * @param newTitle the new title for the note.
     * @return ResponseEntity containing the updated note if successful, or not found response if the note does not exist.
     */
    @PatchMapping("/{id}/title")
    public ResponseEntity<BasicNote> changeNoteTitle(@PathVariable("id") long id, @RequestBody String newTitle) {
        if (isNullOrEmpty(newTitle)) {
            return ResponseEntity.badRequest().build();
        }
        return repo.findById(id).map(note -> {
            note.setTitle(newTitle);
            BasicNote saved = repo.save(note);
            saved.filterFileContent();
            return ResponseEntity.ok(saved);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
