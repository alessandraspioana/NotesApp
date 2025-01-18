package client.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import commons.BasicNote;
import org.junit.jupiter.api.Test;

import java.net.http.HttpClient;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

public class NoteServiceTest {
    private NoteService noteService = new NoteService(HttpClient.newHttpClient(), new ObjectMapper());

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

    @Test
    void testInvalidTagsAndReferences() throws Exception {
        BasicNote basicNote = new BasicNote();
        basicNote.setContent("Incorrect #123@tag format and broken [[Ref]]ending..[[GoodRef]].");

        noteService.updateTagsAndReferences(basicNote);
        assertEquals(Set.of("GoodRef"), basicNote.getReferences(), "Should only extract valid references");
        assertEquals(Set.of(), basicNote.getTags(), "Invalid tags should be ignored");
    }

    // Test-specific subclass to override getAllNotes()
    private class TestableNoteService extends NoteService {
        private final List<BasicNote> testNotes;

        public TestableNoteService(List<BasicNote> testNotes) {
            super(HttpClient.newHttpClient(), new ObjectMapper());
            this.testNotes = testNotes;
        }

        @Override
        public List<BasicNote> getAllNotes() {
            return testNotes;
        }
    }

    @Test
    void testGetAllTags() throws Exception {
        List<BasicNote> allNotes = new ArrayList<>();
        BasicNote note1 = new BasicNote("Note 1");
        note1.setTags(Set.of("tag1", "tag2"));

        BasicNote note2 = new BasicNote("Note 2");
        note2.setTags(Set.of("tag2", "tag3"));

        BasicNote note3 = new BasicNote("Note 3");
        note3.setTags(Set.of("tag4"));

        allNotes.add(note1);
        allNotes.add(note2);
        allNotes.add(note3);

        // Use the test-specific subclass
        NoteService testNoteService = new TestableNoteService(allNotes);

        // Call getAllTags()
        Set<String> tags = testNoteService.getAllTags();

        // Verify results
        assertEquals(Set.of("tag1", "tag2", "tag3", "tag4"), tags);
    }

    @Test
    void testGetAllTagsWithEmptyNotes() throws Exception {
        List<BasicNote> emptyNotes = new ArrayList<>();

        NoteService testNoteService = new TestableNoteService(emptyNotes);

        Set<String> tags = testNoteService.getAllTags();

        assertEquals(new HashSet<>(), tags);
    }

    @Test
    void testUpdateTagsAndReferencesWithMultipleNotes() throws Exception {
        BasicNote note1 = new BasicNote("Note 1");
        note1.setContent("This is a #tag1 and link to [[Note2]].");

        BasicNote note2 = new BasicNote("Note 2");
        note2.setContent("This is a #tag2 and reference to [[Note1]].");

        List<BasicNote> notes = List.of(note1, note2);

        for (BasicNote note : notes) {
            noteService.updateTagsAndReferences(note);
        }

        assertEquals(Set.of("tag1"), note1.getTags());
        assertEquals(Set.of("Note2"), note1.getReferences());

        assertEquals(Set.of("tag2"), note2.getTags());
        assertEquals(Set.of("Note1"), note2.getReferences());
    }

    @Test
    void testUpdateTagsAndReferencesWithEmptyContent() throws Exception {
        BasicNote note = new BasicNote("Empty Content Note");
        note.setContent(""); // empty content

        noteService.updateTagsAndReferences(note);

        assertEquals(Set.of(), note.getTags(), "Empty content should have no tags");
        assertEquals(Set.of(), note.getReferences(), "Empty content should have no references");
    }

    @Test
    void testUpdateTagsAndReferencesWithComplexContent() throws Exception {
        BasicNote note = new BasicNote("Complex Content Note");
        note.setContent("Here is a #tag1, and #tag-with-dash. Invalid [[ref1]][[ref2]].");

        noteService.updateTagsAndReferences(note);

        assertEquals(Set.of("tag1", "tag"), note.getTags(), "Should extract tags as per current implementation");

        assertEquals(Set.of("ref1", "ref2"), note.getReferences(), "Should extract valid references");
    }

    @Test
    void testGetAllTagsFromMultipleNotes() throws Exception {
        BasicNote note1 = new BasicNote("Note 1");
        note1.setTags(Set.of("tag1", "tag2"));

        BasicNote note2 = new BasicNote("Note 2");
        note2.setTags(Set.of("tag3"));

        BasicNote note3 = new BasicNote("Note 3");
        note3.setTags(Set.of("tag2", "tag4"));

        List<BasicNote> notes = List.of(note1, note2, note3);
        NoteService testNoteService = new TestableNoteService(notes);

        Set<String> tags = testNoteService.getAllTags();

        assertEquals(Set.of("tag1", "tag2", "tag3", "tag4"), tags, "Should correctly merge all tags");
    }

    @Test
    void testUpdateTagsAndReferencesWithInvalidContent() throws Exception {
        BasicNote note = new BasicNote("Invalid Content Note");
        note.setContent("#12345 Invalid tag and broken [[ref1]]end.[[GoodRef]]");

        noteService.updateTagsAndReferences(note);

        assertEquals(Set.of("GoodRef"), note.getReferences(), "Should extract valid references only");
        assertEquals(Set.of(), note.getTags(), "Invalid tags should be ignored");
    }

}
