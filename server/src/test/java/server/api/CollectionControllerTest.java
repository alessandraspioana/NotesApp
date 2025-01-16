package server.api;

import commons.Collection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import server.database.CollectionRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class CollectionControllerTest {

    @Mock
    private CollectionRepository repo;

    @InjectMocks
    private CollectionsController collectionsController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAllTest() throws Exception {
        List<Collection> list = new ArrayList<>();
        list.add(new Collection("A"));
        list.add(new Collection("B"));
        list.add(new Collection("C"));

        when(repo.findAll()).thenReturn(list);

        List<Collection> result = collectionsController.getCollections();
        assertEquals(3, result.size());
        verify(repo, times(1)).findAll();
    }

    @Test
    void createTest() {
        Collection c = new Collection("A");
        when(repo.save(c)).thenReturn(c);
        ResponseEntity<Collection> response = collectionsController.createCollection(c);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(c, response.getBody());
        verify(repo, times(1)).save(c);
    }

    @Test
    void updateTest() {
        Collection co = new Collection("A");
        co.setID(1L);
        Collection cn = new Collection("B");
        cn.setID(1L);

        when(repo.findById(1L)).thenReturn(Optional.of(co));
        when(repo.save(co)).thenReturn(co);
        when(repo.save(cn)).thenReturn(cn);

        ResponseEntity<Collection> response = collectionsController.updateName(cn);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(cn, response.getBody());
    }

    @Test
    void updateNonexistentCollectionTest() {
        Collection c = new Collection("A");
        c.setTitle("B");
        c.setID(5L);
        when(repo.findById(1L)).thenReturn(Optional.empty());

        ResponseEntity<Collection> response = collectionsController.updateName(c);
        assertEquals(404, response.getStatusCodeValue());
    }

    @Test
    void statusFoundTest() {
        when(repo.findByTitle("A")).thenReturn(new Collection("A"));
        when(repo.findByTitle("B")).thenReturn(null);

        ResponseEntity<String> response = collectionsController.checksStatus("A");
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Name already used for another collection", response.getBody());
    }

    @Test
    void statusBotFoundTest() {
        when(repo.findByTitle("A")).thenReturn(new Collection("A"));
        when(repo.findByTitle("B")).thenReturn(null);

        ResponseEntity<String> response = collectionsController.checksStatus("B");
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Name available", response.getBody());
    }
}
