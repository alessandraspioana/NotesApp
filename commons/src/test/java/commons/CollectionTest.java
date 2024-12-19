package commons;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CollectionTest {

    @Test
    void testNoArgsConstructor() {
        Collection collection = new Collection();
        assertNull(collection.getID());
        assertNull(collection.getTitle());
        assertNull(collection.getNotes());
    }

    @Test
    void testAllArgsConstructor() {
        List<BasicNote> notes = new ArrayList<>();
        notes.add(new BasicNote());
        Collection collection = new Collection(1L, "Test Collection", notes);

        assertEquals(1L, collection.getID());
        assertEquals("Test Collection", collection.getTitle());
        assertEquals(notes, collection.getNotes());
    }

    @Test
    void testPartialArgsConstructor() {
        Collection collection = new Collection(1L, "Partial Collection");

        assertEquals(1L, collection.getID());
        assertEquals("Partial Collection", collection.getTitle());
        assertNull(collection.getNotes());
    }

    @Test
    void testSettersAndGetters() {
        Collection collection = new Collection();
        collection.setId(1L);
        collection.setTitle("Setter Test");
        List<BasicNote> notes = new ArrayList<>();
        notes.add(new BasicNote());
        collection.setNotes(notes);

        assertEquals(1L, collection.getID());
        assertEquals("Setter Test", collection.getTitle());
        assertEquals(notes, collection.getNotes());
    }


    @Test
    void testEqualsAndHashCode() {
        List<BasicNote> notes1 = new ArrayList<>();
        notes1.add(new BasicNote());

        List<BasicNote> notes2 = new ArrayList<>();
        notes2.add(new BasicNote());

        Collection collection1 = new Collection(1L, "Equal Test", notes1);
        Collection collection2 = new Collection(1L, "Equal Test", notes2);

        assertEquals(collection1, collection2);
        assertEquals(collection1.hashCode(), collection2.hashCode());
    }

    @Test
    void testHashCodeConsistency() {
        List<BasicNote> notes = new ArrayList<>();
        notes.add(new BasicNote());
        Collection collection = new Collection(1L, "Test Collection", notes);

        int hashCode1 = collection.hashCode();
        int hashCode2 = collection.hashCode();

        assertEquals(hashCode1, hashCode2, "hashCode should be consistent across multiple calls");
    }

    @Test
    void testNotEquals() {
        Collection collection1 = new Collection(1L, "Collection 1");
        Collection collection2 = new Collection(2L, "Collection 2");

        assertNotEquals(collection1, collection2);
    }

    @Test
    void testNull() {
        Collection collection1 = new Collection(1L, "Collection 1");
        Collection collection2 = null;

        assertNotEquals(collection1, collection2);
    }

    @Test
    void testToString() {
        List<BasicNote> notes = new ArrayList<>();
        notes.add(new BasicNote());
        Collection collection = new Collection(1L, "String Test", notes);

        String expected = "Collection{id=1, title='String Test', notes=" + notes + "}";
        assertEquals(expected, collection.toString());
    }
}
