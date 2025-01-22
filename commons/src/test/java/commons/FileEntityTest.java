package commons;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

class FileEntityTest {

    @Test
    void nameTest() {
        FileEntity fe = new FileEntity();
        String path = "src/test/java/commons/ye.png";
        File file = new File(path);
        fe.setName(file.getName());
        assertEquals("ye.png", fe.getName());
    }

    @Test
    void typeTest() throws IOException {
        FileEntity fe = new FileEntity();
        String path = "src/test/java/commons/ye.png";
        File file = new File(path);
        fe.setType(Files.probeContentType(file.toPath()));
        assertEquals("image/png", fe.getType());
    }

    @Test
    void contentTest() throws IOException {
        FileEntity fe = new FileEntity();
        String path = "src/test/java/commons/ye.png";
        File file = new File(path);
        byte[] content = Files.readAllBytes(file.toPath());
        fe.setContent(content);
        assertArrayEquals(content, fe.getContent());
    }

    @Test
    void getNote() {
        FileEntity fe = new FileEntity();
        BasicNote note = new BasicNote("title", "content");
        BasicNote note2 = new BasicNote("title", "content");
        fe.setNote(note);
        assertEquals(note2, fe.getNote());
    }

    @Test
    void equalsTestSame() {
        FileEntity fe1 = new FileEntity();
        FileEntity fe2 = new FileEntity();
        BasicNote note = new BasicNote("title", "content");
        BasicNote note2 = new BasicNote("title", "content");
        fe1.setNote(note);
        fe2.setNote(note2);
        assertEquals(fe1, fe2);
    }

    @Test
    void equalsTestDifferent() {
        FileEntity fe1 = new FileEntity();
        FileEntity fe2 = new FileEntity();
        BasicNote note = new BasicNote("title", "content");
        note.id = 1;
        BasicNote note2 = new BasicNote("title2", "content2");
        note2.id = 2;
        fe1.setNote(note);
        fe2.setNote(note2);
        assertNotEquals(fe1, fe2);
    }

    @Test
    void hashCodeTestSame() {
        FileEntity fe1 = new FileEntity();
        FileEntity fe2 = new FileEntity();
        BasicNote note = new BasicNote("title", "content");
        BasicNote note2 = new BasicNote("title", "content");
        fe1.setNote(note);
        fe2.setNote(note2);
        assertEquals(fe1.hashCode(), fe2.hashCode());
    }

    @Test
    void hashCodeTestDifferent() {
        FileEntity fe1 = new FileEntity();
        FileEntity fe2 = new FileEntity();
        BasicNote note = new BasicNote("title", "content");
        BasicNote note2 = new BasicNote("title2", "content2");
        fe1.setNote(note);
        fe2.setNote(note2);
        assertNotEquals(fe1.hashCode(), fe2.hashCode());
    }

    @Test
    void toStringTest() throws IOException {
        FileEntity fe = new FileEntity("name", "type", null, null);
        String representation = fe.toString();
        assertTrue(representation.contains("name=name") &&
                representation.contains("type=type") &&
                representation.contains("content=<null>") &&
                representation.contains("note=<null>"));
    }
}
