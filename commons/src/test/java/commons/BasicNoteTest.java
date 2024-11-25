package commons;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BasicNoteTest {

    BasicNote n1, n2, n3;

    @BeforeEach
    void setupTest() {
        n1 = new BasicNote("note1");
        n2 = new BasicNote("note2");
        n3 = new BasicNote("note1");
    }

    @Test
    void getTitle() {
        assertEquals("note1", n1.getTitle());
        assertEquals("note2", n2.getTitle());
        assertEquals("note1", n3.getTitle());
    }

    @Test
    void setTitle() {
        n1.setTitle("newtitle");
        assertEquals("newtitle", n1.getTitle());
        n1.setTitle("newertitle");
        assertEquals("newertitle", n1.getTitle());
    }

    @Test
    void getContent() {
        assertEquals("", n1.getContent());
        assertEquals("", n2.getContent());
        assertEquals("", n3.getContent());
    }

    @Test
    void setContent() {
        assertEquals("", n1.getContent());
        assertEquals("", n2.getContent());
        assertEquals("", n3.getContent());
    }

    @Test
    void testEquals() {
        assertEquals(n1, n3);
        assertNotEquals(n1, n2);
        assertNotEquals(n2, n3);
        n1.setContent("abcd");
        assertNotEquals(n1, n3);
    }

    @Test
    void testHashCode() {
        // note: a valid hashCode function CAN FAIL this test, but it's very unlikely, and it wouldn't be a good hashCode function anyway
        assertEquals(n1.hashCode(), n3.hashCode());
        assertNotEquals(n1.hashCode(), n2.hashCode());
        assertNotEquals(n2.hashCode(), n3.hashCode());
        n1.setContent("abcd");
        assertNotEquals(n1.hashCode(), n3.hashCode());
    }
}