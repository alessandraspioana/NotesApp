package client.scenes;


import client.services.MarkdownService;
import client.services.NoteService;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class NotesCtrlTest {

    private NotesCtrl errorMarkdown;

    @BeforeAll
    public static void initJavaFX() {
        // Ensures that the JavaFX runtime is initialized
        Platform.startup(() -> {});
    }

    @BeforeEach
    void setUp() {
        MarkdownService service = new MarkdownService();
        errorMarkdown = new NotesCtrl(service, new NoteService());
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

    //Test for spaceAfterStar method
    @Test
    void testSpaceAfterStar(){
        assertTrue(errorMarkdown.spaceAfterStar("* Item"));
        assertTrue(errorMarkdown.spaceAfterStar("*"));
        assertFalse(errorMarkdown.spaceAfterStar("*Item"));
    }

    // Test for spaceAfterNumberList method
    @Test
    void testSpaceAfterNumberList(){
        assertTrue(errorMarkdown.spaceAfterNumberList("1. Item"));
        assertTrue(errorMarkdown.spaceAfterNumberList("1."));
        assertFalse(errorMarkdown.spaceAfterNumberList("1.Item"));
    }

    // Test for onlyHashtags method
    @Test
    void testOnlyHashtags(){
        assertTrue(errorMarkdown.onlyHashtags("#"));
        assertFalse(errorMarkdown.onlyHashtags("###Header"));
        assertTrue(errorMarkdown.onlyHashtags("###"));
    }

    // Test for isBulletList method
    @Test
    void testIsBulletList(){
        assertTrue(errorMarkdown.isBulletList("- Item"));
        assertTrue(errorMarkdown.isBulletList("* Item"));
        assertFalse(errorMarkdown.isBulletList("Item"));
    }

    @Test
    void testIsNumberedList(){
        assertTrue(errorMarkdown.isNumberedList("1. Item"));
        assertTrue(errorMarkdown.isNumberedList("10. Item"));
        assertFalse(errorMarkdown.isNumberedList("Item"));
        assertFalse(errorMarkdown.isNumberedList("1Item"));
    }

    // Test for spaceBetweenParagraphs method
    @Test
    void testSpaceBetweenParagraphs(){
        assertTrue(errorMarkdown.spaceBetweenParagraphs("" , "Text"));
        assertTrue(errorMarkdown.spaceBetweenParagraphs("Text" , ""));
        assertTrue(errorMarkdown.spaceBetweenParagraphs("- Item 1" , "- Item 2"));
        assertTrue(errorMarkdown.spaceBetweenParagraphs("* Item 1" , "* Item 2"));
        assertTrue(errorMarkdown.spaceBetweenParagraphs("1. Item 1" , "2. Item 2"));
        assertFalse(errorMarkdown.spaceBetweenParagraphs("Paragraph 1" , "Paragraph 2"));
    }

}
