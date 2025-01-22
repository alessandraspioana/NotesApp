package server.api;

import commons.BasicNote;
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
    @GetMapping("/collections")
    public List<Collection> getCollections() {
        return collectionRepo.findAll();
    }

    /**
     * Adds a collection to the database
     * @param c the collection to add to the database
     * @return the added collection (might differ from provided one in id)
     */
    @PostMapping("/collections")
    public ResponseEntity<Collection> createCollection(@RequestBody Collection c) {
        Collection res = collectionRepo.save(c);
        return ResponseEntity.ok(res);
    }

    /**
     * Update a collection in the database
     * @param c the collection to update (the id can't be updated so it will be the thing that connects the old collection the provided one)
     * @return the collection after the update
     */
    @PutMapping("/collections/{id}")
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
    @DeleteMapping("/collections")
    public ResponseEntity<Void> deleteCollection(@RequestBody Collection c) {
        if (noteRepo.findByCollection(c).isEmpty()) {
            collectionRepo.delete(c);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/default")
    public ResponseEntity<Collection> getDefault() {
        Optional<Collection> res = collectionRepo.findAll().stream()
                .filter(c -> c.isDefault)
                .findFirst();
        if (res.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(res.get());
    }

    @PostMapping("/default")
    public ResponseEntity<Collection> setDefault(@RequestBody Collection c) {
        List<Collection> defaults = collectionRepo.findAll().stream()
                .filter(x -> x.isDefault)
                .toList();
        for (Collection i : defaults) {
            i.isDefault = false;
            collectionRepo.save(i);
        }
        c.isDefault = true;
        Collection res = collectionRepo.save(c);
        return ResponseEntity.ok(res);
    }

    /**
     * Deletes a collection from the database by its ID.
     * <p>
     * This endpoint deletes the collection with the specified ID if it exists and has no associated notes.
     * If the collection is not found or cannot be deleted due to associated notes, an appropriate HTTP
     * response code is returned.
     * </p>
     *
     * @param id the ID of the collection to delete
     * @return a {@code ResponseEntity} indicating the result of the operation:
     * <ul>
     *     <li>{@code 204 No Content} if the collection is successfully deleted</li>
     *     <li>{@code 404 Not Found} if no collection with the specified ID exists</li>
     *     <li>{@code 400 Bad Request} if the collection has associated notes and cannot be deleted</li>
     * </ul>
     */
    @DeleteMapping("/collections/{id}")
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
    @PostMapping("/collections/status")
    public ResponseEntity<String> checksStatus(@RequestBody String name) {
        if (collectionRepo.findByTitle(name) == null) {
            return ResponseEntity.ok("Name available");
        }
        return ResponseEntity.ok("Name already used for another collection");
    }

    /**
     * Fetch all notes from a specific collection.
     * This endpoint returns a list of all notes associated with the collection identified by the provided ID.
     * If the collection is not found, it returns a 404 Not Found response.
     *
     * @param id the ID of the collection whose notes are to be fetched
     * @return a {@code ResponseEntity} containing the list of notes if the collection exists:
     */
    @GetMapping("/collections/{id}/notes")
    public ResponseEntity<List<BasicNote>> getNotesByCollection(@PathVariable Long id) {
        // Find the collection by ID
        Optional<Collection> collectionOptional = collectionRepo.findById(id);

        // If the collection is not found, return a 404 response
        if (!collectionOptional.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        // Fetch the notes associated with the collection
        Collection collection = collectionOptional.get();
        List<BasicNote> notes = noteRepo.findByCollection(collection);

        // Return the list of notes
        return ResponseEntity.ok(notes);
    }

    /**
     * Fetch all notes from all collections.
     * This endpoint retrieves all notes in the database, regardless of which collection they belong to.
     *
     * @return a {@code ResponseEntity} containing the list of all notes:
     * @code 200 OK with the list of notes if successful
     */
    @GetMapping("/notes")
    public ResponseEntity<List<BasicNote>> getAllNotes() {
        // Fetch all notes from the note repository
        List<BasicNote> allNotes = noteRepo.findAll();

        // Return the list of notes
        return ResponseEntity.ok(allNotes);
    }

    /**
     * Updates the title of an existing collection.
     * This endpoint allows the user to update the title of a collection by providing the collection's ID
     * in the URL path. The ID is used to locate the collection to update. If the collection is found, its
     * title is updated with the provided title from the request body. If the collection is not found, a 404
     * Not Found response is returned. If the update is successful, the updated collection is returned with a
     * 200 OK response
     *
     * @param id the ID of the collection to update. This ID is used to locate the collection in the database.
     * @param updatedCollection a {@link Collection} object that contains the updated title.
     * @return a {@link ResponseEntity} containing the updated {@link Collection} object. If the collection is
     *         found and the title is updated successfully, a 200 OK response is returned with the updated collection.
     *         If the collection is not found, a 404 Not Found response is returned.
     */
    @PutMapping("/collections/{id}/title")
    public ResponseEntity<Collection> updateCollectionTitle(
            @PathVariable Long id,
            @RequestBody Collection updatedCollection) {
        // Find the existing collection by ID
        Optional<Collection> collectionOptional = collectionRepo.findById(id);

        if (!collectionOptional.isPresent()) {
            return ResponseEntity.notFound().build(); // 404 if collection not found
        }

        Collection existingCollection = collectionOptional.get();

        // Update fields (e.g., title) in the existing collection
        if (updatedCollection.getTitle() != null && !updatedCollection.getTitle().isEmpty()) {
            existingCollection.setTitle(updatedCollection.getTitle());
        }

        // Save the updated collection back to the database
        Collection savedCollection = collectionRepo.save(existingCollection);

        // Return the updated collection
        return ResponseEntity.ok(savedCollection);
    }


}

