package client.scenes;

import client.services.MarkdownService;
import client.services.NoteService;
import client.services.TagService;
import client.utils.SynchronizationControl;
import commons.BasicNote;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class NotesCtrlTest {

    private NotesCtrl errorMarkdown;
    private NoteService mockNoteService;
    private MarkdownService markdownService;

    private SynchronizationControl mockSyncControl;


//Modified test so it supports th changes in NotesCtrl
    @BeforeEach
    void setUp() {
        markdownService = new MarkdownService();
        mockNoteService = mock(NoteService.class);
        try {
            mockSyncControl = new SynchronizationControl();
            TagService mockTagService = mock(TagService.class); // Mock the new dependency

            errorMarkdown = new NotesCtrl(markdownService, mockNoteService, mockTagService, mockSyncControl); // Pass the third parameter
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // Test for the spaceAfterHashtag method
    @Test
    void testSpaceAfterHashtag() {
        assertTrue(errorMarkdown.spaceAfterHashtag("# Header"));
        assertTrue(errorMarkdown.spaceAfterHashtag("#"));
        assertFalse(errorMarkdown.spaceAfterHashtag("#Header"));
        assertTrue(errorMarkdown.spaceAfterHashtag("## Header"));
    }

    // Test for the spaceAfterHyphen method
    @Test
    void testSpaceAfterHyphen() {
        assertTrue(errorMarkdown.spaceAfterHyphen("- Item"));
        assertTrue(errorMarkdown.spaceAfterHyphen("-"));
        assertFalse(errorMarkdown.spaceAfterHyphen("-Item"));
    }

    // Test for spaceAfterStar method
    @Test
    void testSpaceAfterStar() {
        assertTrue(errorMarkdown.spaceAfterStar("* Item"));
        assertTrue(errorMarkdown.spaceAfterStar("*"));
        assertFalse(errorMarkdown.spaceAfterStar("*Item"));
    }

    // Test for spaceAfterNumberList method
    @Test
    void testSpaceAfterNumberList() {
        assertTrue(errorMarkdown.spaceAfterNumberList("1. Item"));
        assertTrue(errorMarkdown.spaceAfterNumberList("1."));
        assertFalse(errorMarkdown.spaceAfterNumberList("1.Item"));
    }

    // Test for onlyHashtags method
    @Test
    void testOnlyHashtags() {
        assertTrue(errorMarkdown.onlyHashtags("#"));
        assertFalse(errorMarkdown.onlyHashtags("###Header"));
        assertTrue(errorMarkdown.onlyHashtags("###"));
    }

    // Test for isBulletList method
    @Test
    void testIsBulletList() {
        assertTrue(errorMarkdown.isBulletList("- Item"));
        assertTrue(errorMarkdown.isBulletList("* Item"));
        assertFalse(errorMarkdown.isBulletList("Item"));
    }

    @Test
    void testIsNumberedList() {
        assertTrue(errorMarkdown.isNumberedList("1. Item"));
        assertTrue(errorMarkdown.isNumberedList("10. Item"));
        assertFalse(errorMarkdown.isNumberedList("Item"));
        assertFalse(errorMarkdown.isNumberedList("1Item"));
    }

    // Test for spaceBetweenParagraphs method
    @Test
    void testSpaceBetweenParagraphs() {
        assertTrue(errorMarkdown.spaceBetweenParagraphs("", "Text"));
        assertTrue(errorMarkdown.spaceBetweenParagraphs("Text", ""));
        assertTrue(errorMarkdown.spaceBetweenParagraphs("- Item 1", "- Item 2"));
        assertTrue(errorMarkdown.spaceBetweenParagraphs("* Item 1", "* Item 2"));
        assertTrue(errorMarkdown.spaceBetweenParagraphs("1. Item 1", "2. Item 2"));
        assertFalse(errorMarkdown.spaceBetweenParagraphs("Paragraph 1", "Paragraph 2"));
    }

    /*// Test for saveNote
    @Test
    void testSaveNote() throws Exception {
        BasicNote mockNote = new BasicNote("Test Title", "Test Content");
        errorMarkdown.addNoteToList(mockNote);

        doNothing().when(mockNoteService).updateNote(mockNote);

        errorMarkdown.saveNote();

        verify(mockNoteService, times(1)).updateNote(mockNote);
    }

    // Test for updatePreview
    @Test
    void testUpdatePreview() {
        BasicNote mockNote = new BasicNote("Test Title", "Test Content");
        errorMarkdown.addNoteToList(mockNote);

        String markdownContent = "# Test Markdown";
        errorMarkdown.updatePreview(markdownContent);

        assertEquals(markdownService.convertToHtml(markdownContent), mockNote.getContent());
    }

    // Test for refreshNotesList
    @Test
    void testRefreshNotesList() throws Exception {
        List<BasicNote> mockNotes = new ArrayList<>();
        mockNotes.add(new BasicNote("Title 1", "Content 1"));
        mockNotes.add(new BasicNote("Title 2", "Content 2"));

        when(mockNoteService.getAllNotes()).thenReturn(mockNotes);

        errorMarkdown.refreshNotesList();

        assertEquals(2, errorMarkdown.notesList.getItems().size());
        assertEquals("Title 1", errorMarkdown.notesList.getItems().get(0).getTitle());
        assertEquals("Title 2", errorMarkdown.notesList.getItems().get(1).getTitle());
    }

    // Test for initialize
    @Test
    void testInitialize() throws Exception {
        BasicNote mockNote = new BasicNote("Initial Title", "Initial Content");
        List<BasicNote> mockNotes = List.of(mockNote);

        when(mockNoteService.getAllNotes()).thenReturn(mockNotes);

        errorMarkdown.initialize();

        assertEquals(1, errorMarkdown.notesList.getItems().size());
        assertEquals(mockNote.getTitle(), errorMarkdown.notesList.getItems().get(0).getTitle());
        assertEquals(mockNote.getContent(), errorMarkdown.notesList.getItems().get(0).getContent());
    }*/
}

////package client.scenes;
////
////import client.services.MarkdownService;
////import client.services.NoteService;
////import commons.BasicNote;
////import org.junit.jupiter.api.BeforeEach;
////import org.junit.jupiter.api.Test;
////
////import java.util.ArrayList;
////import java.util.List;
////
////import static org.junit.jupiter.api.Assertions.*;
////import static org.mockito.Mockito.*;
////
////public class NotesCtrlTest {
////
////    private NotesCtrl errorMarkdown;
////    private NoteService mockNoteService;
////    private MarkdownService markdownService;
////
////    @BeforeEach
////    void setUp() {
////        markdownService = new MarkdownService();
////        mockNoteService = mock(NoteService.class);
////        errorMarkdown = new NotesCtrl(markdownService, mockNoteService);
////    }
////
////    // Test for the spaceAfterHashtag method
////    @Test
////    void testSpaceAfterHashtag() {
////        assertTrue(errorMarkdown.spaceAfterHashtag("# Header"));
////        assertTrue(errorMarkdown.spaceAfterHashtag("#"));
////        assertFalse(errorMarkdown.spaceAfterHashtag("#Header"));
////        assertTrue(errorMarkdown.spaceAfterHashtag("## Header"));
////    }
////
////    // Test for the spaceAfterHyphen method
////    @Test
////    void testSpaceAfterHyphen() {
////        assertTrue(errorMarkdown.spaceAfterHyphen("- Item"));
////        assertTrue(errorMarkdown.spaceAfterHyphen("-"));
////        assertFalse(errorMarkdown.spaceAfterHyphen("-Item"));
////    }
////
////    // Test for spaceAfterStar method
////    @Test
////    void testSpaceAfterStar() {
////        assertTrue(errorMarkdown.spaceAfterStar("* Item"));
////        assertTrue(errorMarkdown.spaceAfterStar("*"));
////        assertFalse(errorMarkdown.spaceAfterStar("*Item"));
////    }
////
////    // Test for spaceAfterNumberList method
////    @Test
////    void testSpaceAfterNumberList() {
////        assertTrue(errorMarkdown.spaceAfterNumberList("1. Item"));
////        assertTrue(errorMarkdown.spaceAfterNumberList("1."));
////        assertFalse(errorMarkdown.spaceAfterNumberList("1.Item"));
////    }
////
////    // Test for onlyHashtags method
////    @Test
////    void testOnlyHashtags() {
////        assertTrue(errorMarkdown.onlyHashtags("#"));
////        assertFalse(errorMarkdown.onlyHashtags("###Header"));
////        assertTrue(errorMarkdown.onlyHashtags("###"));
////    }
////
////    // Test for isBulletList method
////    @Test
////    void testIsBulletList() {
////        assertTrue(errorMarkdown.isBulletList("- Item"));
////        assertTrue(errorMarkdown.isBulletList("* Item"));
////        assertFalse(errorMarkdown.isBulletList("Item"));
////    }
////
////    @Test
////    void testIsNumberedList() {
////        assertTrue(errorMarkdown.isNumberedList("1. Item"));
////        assertTrue(errorMarkdown.isNumberedList("10. Item"));
////        assertFalse(errorMarkdown.isNumberedList("Item"));
////        assertFalse(errorMarkdown.isNumberedList("1Item"));
////    }
////
////    // Test for spaceBetweenParagraphs method
////    @Test
////    void testSpaceBetweenParagraphs() {
////        assertTrue(errorMarkdown.spaceBetweenParagraphs("", "Text"));
////        assertTrue(errorMarkdown.spaceBetweenParagraphs("Text", ""));
////        assertTrue(errorMarkdown.spaceBetweenParagraphs("- Item 1", "- Item 2"));
////        assertTrue(errorMarkdown.spaceBetweenParagraphs("* Item 1", "* Item 2"));
////        assertTrue(errorMarkdown.spaceBetweenParagraphs("1. Item 1", "2. Item 2"));
////        assertFalse(errorMarkdown.spaceBetweenParagraphs("Paragraph 1", "Paragraph 2"));
////    }
////
////    // Test for saveNote
////    @Test
////    void testSaveNote() throws Exception {
////        BasicNote mockNote = new BasicNote("Test Title", "Test Content");
////        errorMarkdown.addNoteToList(mockNote);
////
////        doNothing().when(mockNoteService).updateNote(mockNote);
////
////        errorMarkdown.saveNote();
////
////        verify(mockNoteService, times(1)).updateNote(mockNote);
////    }
////
////    // Test for updatePreview
////    @Test
////    void testUpdatePreview() {
////        BasicNote mockNote = new BasicNote("Test Title", "Test Content");
////        errorMarkdown.addNoteToList(mockNote);
////
////        String markdownContent = "# Test Markdown";
////        errorMarkdown.updatePreview(markdownContent);
////
////        assertEquals(markdownService.convertToHtml(markdownContent), mockNote.getContent());
////    }
////
////    // Test for refreshNotesList
////    @Test
////    void testRefreshNotesList() throws Exception {
////        List<BasicNote> mockNotes = new ArrayList<>();
////        mockNotes.add(new BasicNote("Title 1", "Content 1"));
////        mockNotes.add(new BasicNote("Title 2", "Content 2"));
////
////        when(mockNoteService.getAllNotes()).thenReturn(mockNotes);
////
////        errorMarkdown.refreshNotesList();
////
////        assertEquals(2, errorMarkdown.notesList.getItems().size());
////        assertEquals("Title 1", errorMarkdown.notesList.getItems().get(0).getTitle());
////        assertEquals("Title 2", errorMarkdown.notesList.getItems().get(1).getTitle());
////    }
////
////    // Test for initialize
////    @Test
////    void testInitialize() throws Exception {
////        BasicNote mockNote = new BasicNote("Initial Title", "Initial Content");
////        List<BasicNote> mockNotes = List.of(mockNote);
////
////        when(mockNoteService.getAllNotes()).thenReturn(mockNotes);
////
////        errorMarkdown.initialize();
////
////        assertEquals(1, errorMarkdown.notesList.getItems().size());
////        assertEquals(mockNote.getTitle(), errorMarkdown.notesList.getItems().get(0).getTitle());
////        assertEquals(mockNote.getContent(), errorMarkdown.notesList.getItems().get(0).getContent());
////    }
////}

//package client.scenes;
//
//import client.services.MarkdownService;
//import client.services.NoteService;
//import commons.BasicNote;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.Mockito;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//public class NotesCtrlTest {
//
//    private NotesCtrl errorMarkdown;
//    private NoteService mockNoteService;
//    private MarkdownService markdownService;
//
//    @BeforeEach
//    void setUp() {
//        markdownService = new MarkdownService();
//        mockNoteService = mock(NoteService.class);
//        errorMarkdown = new NotesCtrl(markdownService, mockNoteService);
//    }
//
//    // Test for the spaceAfterHashtag method
//    @Test
//    void testSpaceAfterHashtag() {
//        assertTrue(errorMarkdown.spaceAfterHashtag("# Header"));
//        assertTrue(errorMarkdown.spaceAfterHashtag("#"));
//        assertFalse(errorMarkdown.spaceAfterHashtag("#Header"));
//        assertTrue(errorMarkdown.spaceAfterHashtag("## Header"));
//    }
//
//    // Test for the spaceAfterHyphen method
//    @Test
//    void testSpaceAfterHyphen() {
//        assertTrue(errorMarkdown.spaceAfterHyphen("- Item"));
//        assertTrue(errorMarkdown.spaceAfterHyphen("-"));
//        assertFalse(errorMarkdown.spaceAfterHyphen("-Item"));
//    }
//
//    // Test for spaceAfterStar method
//    @Test
//    void testSpaceAfterStar() {
//        assertTrue(errorMarkdown.spaceAfterStar("* Item"));
//        assertTrue(errorMarkdown.spaceAfterStar("*"));
//        assertFalse(errorMarkdown.spaceAfterStar("*Item"));
//    }
//
//    // Test for spaceAfterNumberList method
//    @Test
//    void testSpaceAfterNumberList() {
//        assertTrue(errorMarkdown.spaceAfterNumberList("1. Item"));
//        assertTrue(errorMarkdown.spaceAfterNumberList("1."));
//        assertFalse(errorMarkdown.spaceAfterNumberList("1.Item"));
//    }
//
//    // Test for onlyHashtags method
//    @Test
//    void testOnlyHashtags() {
//        assertTrue(errorMarkdown.onlyHashtags("#"));
//        assertFalse(errorMarkdown.onlyHashtags("###Header"));
//        assertTrue(errorMarkdown.onlyHashtags("###"));
//    }
//
//    // Test for isBulletList method
//    @Test
//    void testIsBulletList() {
//        assertTrue(errorMarkdown.isBulletList("- Item"));
//        assertTrue(errorMarkdown.isBulletList("* Item"));
//        assertFalse(errorMarkdown.isBulletList("Item"));
//    }
//
//    @Test
//    void testIsNumberedList() {
//        assertTrue(errorMarkdown.isNumberedList("1. Item"));
//        assertTrue(errorMarkdown.isNumberedList("10. Item"));
//        assertFalse(errorMarkdown.isNumberedList("Item"));
//        assertFalse(errorMarkdown.isNumberedList("1Item"));
//    }
//
//    // Test for spaceBetweenParagraphs method
//    @Test
//    void testSpaceBetweenParagraphs() {
//        assertTrue(errorMarkdown.spaceBetweenParagraphs("", "Text"));
//        assertTrue(errorMarkdown.spaceBetweenParagraphs("Text", ""));
//        assertTrue(errorMarkdown.spaceBetweenParagraphs("- Item 1", "- Item 2"));
//        assertTrue(errorMarkdown.spaceBetweenParagraphs("* Item 1", "* Item 2"));
//        assertTrue(errorMarkdown.spaceBetweenParagraphs("1. Item 1", "2. Item 2"));
//        assertFalse(errorMarkdown.spaceBetweenParagraphs("Paragraph 1", "Paragraph 2"));
//    }
//
//    /*
//    // Test for saveNote
//    @Test
//    void testSaveNote() throws Exception {
//        BasicNote mockNote = new BasicNote("Test Title", "Test Content");
//        errorMarkdown.addNoteToList(mockNote);
//
//        doNothing().when(mockNoteService).updateNote(mockNote);
//
//        errorMarkdown.saveNote();
//
//        verify(mockNoteService, times(1)).updateNote(mockNote);
//    }
//
//    // Test for updatePreview
//    @Test
//    void testUpdatePreview() {
//        BasicNote mockNote = new BasicNote("Test Title", "Test Content");
//        errorMarkdown.addNoteToList(mockNote);
//
//        String markdownContent = "# Test Markdown";
//        errorMarkdown.updatePreview(markdownContent);
//
//        assertEquals(markdownService.convertToHtml(markdownContent), mockNote.getContent());
//    }
//
//    // Test for refreshNotesList
//    @Test
//    void testRefreshNotesList() throws Exception {
//        List<BasicNote> mockNotes = new ArrayList<>();
//        mockNotes.add(new BasicNote("Title 1", "Content 1"));
//        mockNotes.add(new BasicNote("Title 2", "Content 2"));
//
//        when(mockNoteService.getAllNotes()).thenReturn(mockNotes);
//
//        errorMarkdown.refreshNotesList();
//
//        assertEquals(2, errorMarkdown.notesList.getItems().size());
//        assertEquals("Title 1", errorMarkdown.notesList.getItems().get(0).getTitle());
//        assertEquals("Title 2", errorMarkdown.notesList.getItems().get(1).getTitle());
//    }
//
//    // Test for initialize
//    @Test
//    void testInitialize() throws Exception {
//        BasicNote mockNote = new BasicNote("Initial Title", "Initial Content");
//        List<BasicNote> mockNotes = List.of(mockNote);
//
//        when(mockNoteService.getAllNotes()).thenReturn(mockNotes);
//
//        errorMarkdown.initialize();
//
//        assertEquals(1, errorMarkdown.notesList.getItems().size());
//        assertEquals(mockNote.getTitle(), errorMarkdown.notesList.getItems().get(0).getTitle());
//        assertEquals(mockNote.getContent(), errorMarkdown.notesList.getItems().get(0).getContent());
//    }
//    */
//}