package client.services;

import commons.BasicNote;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TagServiceTest {

    private TagService tagService;

    @BeforeEach
    void setUp() {
        tagService = new TagService(); // Initialize a new TagService instance before each test
    }

    @Test
    void testExtractTags_withSingleTag() {
        String content = "#tag1";
        Set<String> extractedTags = tagService.extractTags(content);

        assertEquals(Set.of("tag1"), extractedTags); // Ensure the tag is correctly extracted
    }

    @Test
    void testExtractTags_withMultipleTags() {
        String content = "#tag1 #tag2 #tag3";
        Set<String> extractedTags = tagService.extractTags(content);

        assertTrue(extractedTags.contains("tag1"));
        assertTrue(extractedTags.contains("tag2"));
        assertTrue(extractedTags.contains("tag3"));
        assertEquals(3, extractedTags.size());
    }

    @Test
    void testExtractTags_withNoTags() {
        String content = "No tags here.";
        Set<String> extractedTags = tagService.extractTags(content);

        assertTrue(extractedTags.isEmpty());
    }

    @Test
    void testExtractTags_withEmptyContent() {
        String content = "";
        Set<String> extractedTags = tagService.extractTags(content);

        assertTrue(extractedTags.isEmpty());
    }

    @Test
    void testExtractTags_withNullContent() {
        String content = null;
        Set<String> extractedTags = tagService.extractTags(content);

        assertTrue(extractedTags.isEmpty());
    }

    @Test
    void testGetAllTags_afterExtractingTags() {
        tagService.extractTags("#tag1 #tag2");
        tagService.extractTags("#tag3");

        Set<String> allTags = tagService.getAllTags();

        assertTrue(allTags.contains("tag1"));
        assertTrue(allTags.contains("tag2"));
        assertTrue(allTags.contains("tag3"));
        assertEquals(3, allTags.size());
    }

    @Test
    void testClearTags() {
        tagService.extractTags("#tag1 #tag2");

        assertFalse(tagService.getAllTags().isEmpty());

        tagService.clearTags();

        assertTrue(tagService.getAllTags().isEmpty());
    }

    @Test
    void testMakeTagClickable() {
        String tag = "tag1";
        String clickableTag = tagService.makeTagClickable(tag);

        assertEquals("<a href='#' onclick='handleTagClick(\"tag1\")'>#tag1</a>", clickableTag);
    }

//    @Test
//    void testUpdateTagsForNoteContent_withValidNote() throws Exception {
//        BasicNote note = new BasicNote();
//        note.setContent("#tag1 #tag2");
//
//        tagService.updateTagsForNoteContent(note);
//
//        assertTrue(note.getTags().contains("tag1"));
//        assertTrue(note.getTags().contains("tag2"));
//        assertEquals(2, note.getTags().size());
//    }

    @Test
    void testUpdateTagsForNoteContent_withNullNote() {
        assertDoesNotThrow(() -> tagService.updateTagsForNoteContent(null));
    }

//    @Test
//    void testUpdateTagsForNoteContent_withNullContent() throws Exception {
//        BasicNote note = new BasicNote();
//        note.setContent(null);
//
//        tagService.updateTagsForNoteContent(note);
//
//        assertTrue(note.getTags().isEmpty());
//    }
}
