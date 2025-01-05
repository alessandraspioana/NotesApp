package commons;

import jakarta.persistence.*;

import java.util.List;
import java.util.Objects;

@Entity
public class Collection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    @OneToMany(mappedBy = "collection", cascade = CascadeType.ALL)
    private List<BasicNote> notes;

    /**
     * Constructs a Collection with the specified id, title, and list of notes.
     *
     * @param id    the unique identifier of the collection.
     * @param title the title of the collection.
     * @param notes the list of notes associated with the collection.
     */
    public Collection(Long id, String title, List<BasicNote> notes) {
        this.id = id;
        this.title = title;
        this.notes = notes;
    }

    /**
     * Constructs a Collection with the specified id, title, and list of notes.
     *
     * @param title the title of the collection.
     */
    public Collection(String title) {
        this.title = title;
    }

    /**
     * Constructs a Collection with the specified id and title.
     *
     * @param id    the unique identifier of the collection.
     * @param title the title of the collection.
     */
    public Collection(Long id, String title) {
        this.id = id;
        this.title = title;
    }

    public Collection() {

    }

    /**
     * Returns the unique identifier of the collection.
     *
     * @return the collection ID.
     */
    public Long getID() {
        return id;
    }

    /**
     * Sets the unique identifier for the collection.
     *
     * @param id the collection ID to set.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Returns the title of the collection.
     *
     * @return the collection title.
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the title of the collection.
     *
     * @param title the collection title to set.
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Returns the list of notes associated with the collection.
     *
     * @return the list of notes.
     */
    public List<BasicNote> getNotes() {
        return notes;
    }

    /**
     * Sets the list of notes associated with the collection.
     *
     * @param notes the list of notes to set.
     */
    /**
     * Sets the name of the collection.
     *
     * @param name the new name for the collection.
     */
    public void setName(String name) {
        this.title = name;
    }

    /**
     * Retrieves the name of the collection.
     *
     * @return the name of the collection.
     */
    public String getName() {
        return this.title;
    }

    /**
     * Sets the ID of the collection.
     *
     * @param id the new ID for the collection.
     */
    public void setID(Long id) {
        this.id = id;
    }

    public void setNotes(List<BasicNote> notes) {
        this.notes = notes;
    }

    /**
     * Compares this collection to another object for equality. Two collections are considered equal if
     * they have the same id, title, and list of notes.
     *
     * @param o the object to compare with.
     * @return true if the specified object is equal to this collection; false otherwise.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Collection that = (Collection) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(title, that.title) &&
                Objects.equals(notes, that.notes);
    }

    /**
     * Returns a hash code value for the collection based on its id, title, and notes.
     *
     * @return the hash code of this collection.
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, title, notes);
    }

    /**
     * Returns a string representation of the collection, including its id, title, and notes.
     *
     * @return a string representation of the collection.
     */
    @Override
    public String toString() {
        return title;
    }

    /**
     * Adds a note to the collection.
     *
     * @param note the note to add.
     */
    public void addNote(BasicNote note) {
        if (!notes.contains(note)) {
            notes.add(note);
            note.setCollection(this);
        }
    }

    /**
     * Removes a note from the collection.
     *
     * @param note the note to remove.
     */
    public void removeNote(BasicNote note) {
        if (notes.contains(note)) {
            notes.remove(note);
            note.setCollection(null);
        }
    }

    /**
     * Checks if the collection has any notes.
     *
     * @return true if the collection contains notes, false otherwise.
     */
    public boolean hasNotes() {
        return !notes.isEmpty();
    }


}
