package client.services;

import commons.BasicNote;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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

    @Test
    void testInvalidTagsAndReferences() throws Exception {
        BasicNote basicNote = new BasicNote();
        basicNote.setContent("Incorrect #123@tag format and broken [[Ref]]ending..[[GoodRef]].");

        noteService.updateTagsAndReferences(basicNote);
        assertEquals(Set.of("GoodRef"), basicNote.getReferences(), "Should only extract valid references");
        assertEquals(Set.of(), basicNote.getTags(), "Invalid tags should be ignored");
    }

    @Test
    void testgetAllTags() throws Exception {
        BasicNote note1 = new BasicNote("Note 1");
        note1.setTags(Set.of("tag1", "tag2"));

        BasicNote note2 = new BasicNote("Note 2");
        note2.setTags(Set.of("tag2", "tag3"));

        BasicNote note3 = new BasicNote("Note 3");
        note3.setTags(Set.of("tag4"));

        // Mock the list of notes returned by getAllNotes()
        NoteService mockNoteService = spy(noteService);
        doReturn(List.of(note1, note2, note3)).when(mockNoteService).getAllNotes();

        // Test getAllTags()
        Set<String> tags = mockNoteService.getAllTags();

        // Check the set of tags
        assertEquals(Set.of("tag1", "tag2", "tag3", "tags4"), tags);
    }

    // Performance test when the amount of notes is large
    @Test
    void testGetAllTagsWithLargeDataset() throws Exception {
        List<BasicNote> largeDataset = new ArrayList<>();
        for(int i=1; i <= 1000; i++){
            BasicNote note = new BasicNote("Note " + i);
            note.setTags(Set.of("tag" + i, "commonTag"));
            largeDataset.add(note);
        }

        NoteService mockNoteService = spy(noteService);
        doReturn(largeDataset).when(mockNoteService).getAllNotes();

        Set<String> tags = mockNoteService.getAllTags();
        assertEquals(1001, tags.size());  // 1000 unique tags + "commonTag"
    }

}
