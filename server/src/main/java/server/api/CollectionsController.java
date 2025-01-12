package server.api;

import commons.Collection;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.CollectionRepository;
import server.database.NoteRepository;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/collection")
public class CollectionsController {

    private final CollectionRepository collectionRepo;
    private final NoteRepository noteRepo;

    /**
     * The constructor
     * @param collectionRepo injected collection repository
     * @param noteRepo injected note repository
     */
    public CollectionsController(CollectionRepository collectionRepo, NoteRepository noteRepo) {
        this.collectionRepo = collectionRepo;
        this.noteRepo = noteRepo;
    }

    /**
     * endpoint to get a list of all collections in the database
     * @return the list of all collections in the database
     */
    @GetMapping("/getCollections")
    public List<Collection> getCollections() {
        return collectionRepo.findAll();
    }

    /**
     * Adds a collection to the database
     * @param c the collection to add to the database
     * @return the added collection (might differ from provided one in id)
     */
    @PostMapping("/createCollection")
    public ResponseEntity<Collection> createCollection(@RequestBody Collection c) {
        Collection res = collectionRepo.save(c);
        return ResponseEntity.ok(res);
    }

    /**
     * Update a collection in the database
     * @param c the collection to update (the id can't be updated so it will be the thing that connects the old collection the provided one)
     * @return the collection after the update
     */
    @PutMapping("/updateName")
    public ResponseEntity<Collection> updateName(@RequestBody Collection c) {
        if (collectionRepo.findById((long) c.getID()).isPresent()) {
            Collection saved = collectionRepo.save(c);
            return ResponseEntity.ok(saved);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Delete a collection from the database
     * @param c the collection to delete (only its id is the part that matters)
     * @return no content response if successful
     */
    @DeleteMapping("/deleteCollection")
    public ResponseEntity<Void> deleteCollection(@RequestBody Collection c) {
        if (noteRepo.findByCollection(c).isEmpty()) {
            collectionRepo.delete(c);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    // Delete Collection by ID
    @DeleteMapping("/deleteCollection/{id}")
    public ResponseEntity<Void> deleteCollectionByID(@PathVariable Long id) {
        // Find the collection by ID
        Optional<Collection> collectionOptional = collectionRepo.findById(id);

        if (!collectionOptional.isPresent()) {
            return ResponseEntity.notFound().build(); // 404 if collection not found
        }

        Collection collection = collectionOptional.get();

        // Check if there are any notes associated with the collection
        if (!noteRepo.findByCollection(collection).isEmpty()) {
            return ResponseEntity.badRequest().build(); // 400 if there are notes in the collection
        }

        // Delete the collection
        collectionRepo.delete(collection);
        return ResponseEntity.noContent().build(); // 204 if deletion is successful
    }


    /**
     * Check the status of a collection (does it exist, is the name available)
     * @param name the collection to check
     * @return a string with the status info
     */
    @PostMapping("/check")
    public ResponseEntity<String> checksStatus(@RequestBody String name) {
        if (collectionRepo.findByTitle(name) == null) {
            return ResponseEntity.ok("Name available");
        }
        return ResponseEntity.ok("Name already used for another collection");
    }
}
