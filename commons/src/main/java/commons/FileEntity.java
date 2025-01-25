package commons;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Entity
public class FileEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    @Column(nullable = false)
    private String name;

    private String type;

    @Lob
    private byte[] content;

    @JsonIgnore
    @ManyToOne
    //@OneToMany(mappedBy = "note_id", cascade = CascadeType.ALL)
    private BasicNote note;

    @JoinColumn(name = "note_id", nullable = false)
    public long noteID;

    private String date;

    private String time;

    private String size;

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    /**
     * empty constructor needed for JPA
     */
    public FileEntity() {}

    /**
     * basic constructor for FileEntity
     * @param name name of file
     * @param type filetype (png, jpeg, mp3, etc.)
     * @param content the media itself
     * @param note the note that the file belongs to
     */
    public FileEntity(String name, String type, byte[] content, BasicNote note) {
        this.name = name;
        this.type = type;
        this.content = content;
        this.note = note;
    }

    /**
     * getter for id
     * @return id of file
     */
    public long getId() {
        return id;
    }

    /**
     * getter for name
     * @return name of file
     */
    public String getName() {
        return name;
    }

    /**
     * setter for name
     * @param name updated name of file
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * getter for file type
     * @return file type
     */
    public String getType() {
        return type;
    }

    /**
     * setter for type
     * @param type updated file type
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * getter for content
     * @return content of file
     */
    public byte[] getContent() {
        return content;
    }

    /**
     * setter for content
     * @param content updated file content
     */
    public void setContent(byte[] content) {
        this.content = content;
    }

    /**
     * getter for note
     * @return note associated with file
     */
    public BasicNote getNote() {
        return note;
    }

    /**
     * setter for note
     * @param note updated note that is associated with file
     */
    public void setNote(BasicNote note) {
        this.note = note;
        this.noteID = note.getID();
    }

    /**
     * toString method for FileEntity
     * @return file in a human-readable format
     */
    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, ToStringStyle.MULTI_LINE_STYLE);
    }

    /**
     * equals method for FileEntity
     * @param o object that is being compared
     * @return boolean representing equality
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        FileEntity that = (FileEntity) o;
        return id == that.id && noteID == that.noteID && Objects.equals(name, that.name) && Objects.equals(type, that.type);
    }

    /**
     * hashCode method for FileEntity
     * @return hashCode of file
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, name, type, Arrays.hashCode(content), note);
    }

    public void setToNoContent(FileEntity f) {
        this.id = f.id;
        this.name = f.name;
        this.type = f.type;
        this.content = null;
        this.note = f.note;
        this.noteID = f.noteID;
    }
}

