package server.api;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import commons.BasicNote;
import server.database.NoteRepository;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final Random random;
    private final NoteRepository repo;

    public NoteController(Random random, NoteRepository repo) {
        this.random = random;
        this.repo = repo;
    }

    @GetMapping(path = { "", "/" })
    public List<BasicNote> getAll() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<BasicNote> getById(@PathVariable("id") long id) {
        if (id < 0 || !repo.existsById(id)) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(repo.findById(id).get());
    }

    @PostMapping(path = { "", "/" })
    public ResponseEntity<BasicNote> add(@RequestBody BasicNote note) {

        if (isNullOrEmpty(note.getContent())) {
            return ResponseEntity.badRequest().build();
        }

        BasicNote saved = repo.save(note);
        return ResponseEntity.ok(saved);
    }

    private static boolean isNullOrEmpty(String s) {
        return s == null || s.isEmpty();
    }

    @GetMapping("/rnd")
    public ResponseEntity<BasicNote> getRandom() {
        var notes = repo.findAll();
        if (notes.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        var idx = random.nextInt(notes.size());
        return ResponseEntity.ok(notes.get(idx));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable("id") long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<BasicNote> updateNote(@PathVariable("id") long id, @RequestBody BasicNote updatedNote) {
        return repo.findById(id).map(note -> {
            note.setTitle(updatedNote.getTitle());
            note.setContent(updatedNote.getContent());
            BasicNote saved = repo.save(note);
            return ResponseEntity.ok(saved);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Query notes by title or content
    @GetMapping("/search")
    public ResponseEntity<List<BasicNote>> searchNotes(@RequestParam("query") String query) {
        if (isNullOrEmpty(query)) {
            return ResponseEntity.badRequest().build();
        }
        List<BasicNote> result = repo.findAll().stream()
                .filter(note -> note.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                        note.getContent().toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    // Change a note's title by ID
    @PatchMapping("/{id}/title")
    public ResponseEntity<BasicNote> changeNoteTitle(@PathVariable("id") long id, @RequestBody String newTitle) {
        if (isNullOrEmpty(newTitle)) {
            return ResponseEntity.badRequest().build();
        }
        return repo.findById(id).map(note -> {
            note.setTitle(newTitle);
            BasicNote saved = repo.save(note);
            return ResponseEntity.ok(saved);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }
    }
