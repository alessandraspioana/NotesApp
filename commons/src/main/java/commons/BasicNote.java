package commons;

import jakarta.persistence.*;

import java.util.*;

@Entity
public class BasicNote implements Note {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    public long id;

    private String title;
    private Long IdOfCollection;
    @Column(length = 1<<20)
    private String content;

    @OneToMany
    @JoinColumn(name = "fileEntityId", insertable = true, updatable = true)
    public List<FileEntity> fileEntityList;

    //Transient fields for tags and references
    @Transient
    private Set<String> tags = new HashSet<>();

    @Transient
    private Set<String> references = new HashSet<>();

    @ManyToOne
    @JoinColumn(name = "collection_ID", insertable = false, updatable = true)
    private Collection collection;

    /**
     * The BasicNote constructor, title has to be passed as a parameter,
     * the content will be initialized to an empty String
     * @param startTitle the title of the created note
     * @param selectedCollectionId the ID of the collection to which the note belongs
     */
    public BasicNote(String startTitle, Long selectedCollectionId) {
        title = startTitle;
        content = "";
        IdOfCollection = selectedCollectionId;
        fileEntityList = new ArrayList<>();
    }

    public BasicNote(String startTitle) {
        this.title = startTitle;
        this.content = "";
        this.IdOfCollection = null; // Set to null or a default value
        this.fileEntityList = new ArrayList<>();
    }


    /**
     * empty constructor needed for JPA
     */
    public BasicNote() {
        //no-argument constructor
    }

    /**
     * constructor with both title and content being initiated
     * @param title title of note
     * @param content text of the note
     */
    public BasicNote(String title, String content) {
        this.title = title;
        this.content = content;
        fileEntityList = new ArrayList<>();
    }

    /**
     * Retrieves the ID of the collection to which this note belongs.
     *
     * @return the ID of the collection
     */
    public Long getIdOfCollection() {
        return IdOfCollection;
    }

    /**
     * Sets the ID of the collection to which this note belongs.
     *
     * @param idOfCollection the ID of the collection to set
     */
    public void setIdOfCollection(Long idOfCollection) {
        this.IdOfCollection = idOfCollection;
    }

    /**
     * get the note's title
     *
     * @return the title as a String
     */
    @Override
    public String getTitle() {
        return title;
    }

    /**
     * set the note's title
     *
     * @param newTitle the new title for the note
     */
    @Override
    public void setTitle(String newTitle) {
        title = newTitle;
    }

    /**
     * get the note's content
     *
     * @return the content as a String
     */
    @Override
    public String getContent() {
        return content;
    }

    /**
     * set the note's content
     *
     * @param newContent the new content for the note
     */
    @Override
    public void setContent(String newContent) {
        content = newContent;
    }

    /**
     * Get the note's database ID
     * @return the ID
     */
    public long getID() {
        return id;
    }

    /**
     * Set the note's database ID
     * @param id - the new id for the note
     */
    public void setId(long id) {
        this.id = id;
    }

    /**
     * getter for the list of embedded files for a note
     * @return all files associated with the note
     */
    public List<FileEntity> getFileEntityList() {
        return fileEntityList;
    }

    /**
     * this method adds a file to a certain note
     * @param fileEntity the file that is being added
     */
    public void addFileEntity(FileEntity fileEntity) {
        fileEntity.setNote(this);
        fileEntityList.add(fileEntity);
    }

    /**
     * this method removes a file from a certain note
     * @param fileEntity the file that is being removed
     */
    public void removeFileEntity(FileEntity fileEntity) {
        fileEntityList.remove(fileEntity);
    }

    public List<String> fileNames() {
        List<String> fileNames = new ArrayList<>();
        for (FileEntity fileEntity : fileEntityList) {
            fileNames.add(fileEntity.getName());
        }
        return fileNames;
    }

    /**
     * checks if two note objects are equal
     * @param o the object to check against
     * @return true if equal, 0 otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        BasicNote basicNote = (BasicNote) o;
        return Objects.equals(title, basicNote.title) && Objects.equals(content, basicNote.content);
    }

    /**
     * Retrieves the collection associated with this note.
     *
     * @return the collection of the note.
     */
    public Collection getCollection() {
        return this.collection;
    }

    public void setCollection(Collection collection) {
        // Remove this note from the current collection if it exists
        if (this.collection != null && this.collection != collection) {
            this.collection.getNotes().remove(this);
        }

        // Update the collection reference
        this.collection = collection;

        // Add this note to the new collection if it's not already added
        if (collection != null && !collection.getNotes().contains(this)) {
            collection.getNotes().add(this);
        }
    }

    /**
     * the standard hashCode method
     * @return the note's hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(title, content);
    }

    /**
     * returns the string representation of the note which is IT'S TITLE
     * @return the note's title
     */
    @Override
    public String toString() {
        return this.title;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags;
    }

    public Set<String> getReferences() {
        return references;
    }

    public void setReferences(Set<String> references) {
        this.references = references;
    }

    public void filterFileContent() {
        for (FileEntity i : getFileEntityList()) {
            i.setContent(null);
        }
    }

    public void setTo(BasicNote target) {
        this.id = target.id;
        this.title = target.title;
        this.IdOfCollection = target.IdOfCollection;
        this.content = target.content;
        this.fileEntityList = new ArrayList<>(target.fileEntityList);
        this.tags = new HashSet<>(target.tags);
        this.references = new HashSet<>(target.references);
        this.collection = target.collection;
    }
}

