package client.services;

import commons.BasicNote;
import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

public class NoteServiceTest {
    private final NoteService noteService = new NoteService();

    @Test
    void testUpdateTagsAndReferences() throws Exception {
        BasicNote basicNote = new BasicNote();
        basicNote.setContent("This is a #tag1 and another #tag2. Link to [[Note1]] and [[Note2]].");

        noteService.updateTagsAndReferences(basicNote);
        assertEquals(Set.of("tag1", "tag2"), basicNote.getTags());
        assertEquals(Set.of("Note1", "Note2"), basicNote.getReferences());
    }

    @Test
    void testNoTagsOrReferences() throws Exception {
        BasicNote basicNote = new BasicNote();
        basicNote.setContent("This content has no tags or references.");

        noteService.updateTagsAndReferences(basicNote);
        assertEquals(Set.of(), basicNote.getTags());
        assertEquals(Set.of(), basicNote.getReferences());
    }

    @Test
    void testDuplicateTagsAndReferences() throws Exception {
        BasicNote basicNote = new BasicNote("Duplicate Test");
        basicNote.setContent("This is a #tag1 and another #tag1." +
                "Link to [[Note1]] and [[Note1]].");

        noteService.updateTagsAndReferences(basicNote);
        assertEquals(Set.of("tag1"), basicNote.getTags(), "Tags should be unique");
        assertEquals(Set.of("Note1"), basicNote.getReferences(), "References should be unique");
    }

    void testInvalidTagsAndReferences() throws Exception {
        BasicNote basicNote = new BasicNote();
        basicNote.setContent("Incorrect #123@tag format and broken [[Ref]]ending..[[GoodRef]].");

        noteService.updateTagsAndReferences(basicNote);
        assertEquals(Set.of("GoodRef"), basicNote.getReferences(), "Should only extract valid references");
        assertEquals(Set.of(), basicNote.getTags(), "Invalid tags should be ignored");
    }
}
