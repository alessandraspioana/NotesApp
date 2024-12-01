package client.scenes;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.web.WebView;

import org.mockito.internal.matchers.Not;
import static org.junit.jupiter.api.Assertions.*;

import javax.swing.*;
import java.util.List;

public class NotesCtrlTest {

    private NotesCtrl errorMarkdown;
    private TextArea textArea;
    private CheckBox checkBox;
    private TextArea errorBox;

    @BeforeEach
    void setUp() {
        textArea = new TextArea();
        checkBox = new CheckBox();
        errorBox = new TextArea();
        errorMarkdown = new NotesCtrl();
    }

    // Tests for getErrors method
    @Test
    void testGetErrors() {
        textArea.setText("#Header\n-Item\n1Item");
        List<String> errors = errorMarkdown.getErrors();

        assertEquals(3, errors.size());
        assertTrue(errors.contains("Line 1: Consider adding a space after the #"));
        assertTrue(errors.contains("Line 2: Consider adding a space after the -"));
        assertTrue(errors.contains("Line 2: Consider adding a space after the number"));
    }

    @Test
    void testGetErrors_NoErrors() {
        textArea.setText("# Header\n- Item\n1 Item");
        List<String> errors = errorMarkdown.getErrors();

        assertTrue(errors.isEmpty());
    }

    // Test for the spaceAfterHashtag method
    @Test
    void testSpaceAfterHashtag() {
        assertTrue(errorMarkdown.spaceAfterHashtag("# Header"));
        assertFalse(errorMarkdown.spaceAfterHashtag("#"));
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
        assertFalse(errorMarkdown.onlyHashtags("###"));
    }

    // Test for isBulletList method
    @Test
    void testIsBulletList(){
        assertTrue(errorMarkdown.isBulletList("- Item"));
        assertTrue(errorMarkdown.isBulletList("* Item"));
        assertFalse(errorMarkdown.isBulletList("Item"));
    }

    // Test for isNumberedList method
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
