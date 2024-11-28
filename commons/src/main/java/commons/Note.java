package commons;

public interface Note {

    /**
     * get the note's title
     * @return the title as a String
     */
    String getTitle();

    /**
     * set the note's title
     * @param newTitle the new title for the note
     */
    void setTitle(String newTitle);

    /**
     * get the note's content
     * @return the content as a String
     */
    String getContent();

    /**
     * set the note's content
     * @param newContent the new content for the note
     */
    void setContent(String newContent);

    /**
     * checks if two note objects are equal
     * @param o the object to check against
     * @return true if equal, 0 otherwise
     */
    @Override
    boolean equals(Object o);

    /**
     * the standard hashCode method
     * @return the note's hash code
     */
    @Override
    int hashCode();
}
