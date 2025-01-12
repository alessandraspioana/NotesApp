package client.scenes;
import commons.BasicNote;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;

public class NotesCtrlFeatureTest {
    private NotesCtrl notesCtrl;

    @BeforeAll
    static void initializeJavaFX() throws Exception {
        //make sure the only initialization of JavaFX platform
        CountDownLatch latch = new CountDownLatch(1);
        Platform.startup(latch::countDown);
        latch.await();
    }

    @BeforeEach
    void setUp() {
        // Initialize NotesCtrl
        notesCtrl = new NotesCtrl(null, null);
        notesCtrl.tagFilter = new ComboBox<>();
        notesCtrl.notesList = new ListView<>();

        // mock some data
        List<BasicNote> testNotes = List.of(
                new BasicNote("Note1", "Content with #Tag1 and #Tag2"),
                new BasicNote("Note2", "Content with #Tag2 only"),
                new BasicNote("Note3", "Content with #Tag3")
        );
        notesCtrl.notesList.getItems().addAll(testNotes);

        List<String> tags = List.of("Tag1", "Tag2", "Tag3");
        for (String tag : tags) {
            CheckBox checkBox = new CheckBox(tag);
            notesCtrl.tagFilter.getItems().add(checkBox);
        }
    }

    @Test
    void testClearTags() throws Exception {
        // use Platform.runLater to execute in the thread of JavaFX
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                // select all tags
                for (Object item : notesCtrl.tagFilter.getItems()) {
                    if (item instanceof CheckBox checkBox) {
                        checkBox.setSelected(true);
                    }
                }

                // call clearTags
                notesCtrl.clearTags();

                // check all tags that are not selected
                for (Object item : notesCtrl.tagFilter.getItems()) {
                    if (item instanceof CheckBox checkBox) {
                        assertFalse(checkBox.isSelected(), "Tag should be unselected");
                    }
                }

                // check if all notes are loaded
                assertEquals(3, notesCtrl.notesList.getItems().size());
            } finally {
                latch.countDown();
            }
        });
        latch.await();
    }

    @Test
    void testFilterNotesByTags() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                for (Object item : notesCtrl.tagFilter.getItems()) {
                    if (item instanceof CheckBox checkBox && (checkBox.getText().equals("Tag1") || checkBox.getText().equals("Tag2"))) {
                        checkBox.setSelected(true);
                    }
                }

                notesCtrl.filterNotesByTags();

                ObservableList<BasicNote> filteredNotes = notesCtrl.notesList.getItems();
                assertEquals(1, filteredNotes.size());
                assertEquals("Note1", filteredNotes.get(0).getTitle());
            } finally {
                latch.countDown();
            }
        });
        latch.await();
    }

    @Test
    void testHandleLinkClickWithTag() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                String clickedData = "tag:Tag2";
                notesCtrl.handleLinkClick(clickedData);

                boolean isTag2Selected = false;
                for (Object item : notesCtrl.tagFilter.getItems()) {
                    if (item instanceof CheckBox checkBox && checkBox.getText().equals("Tag2")) {
                        isTag2Selected = checkBox.isSelected();
                        break;
                    }
                }
                assertTrue(isTag2Selected, "Tag2 should be selected");

                ObservableList<BasicNote> filteredNotes = notesCtrl.notesList.getItems();
                assertEquals(2, filteredNotes.size());
            } finally {
                latch.countDown();
            }
        });
        latch.await();
    }

    @Test
    void testHandleLinkClickWithNote() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                String clickedData = "note:Note3";
                notesCtrl.handleLinkClick(clickedData);

                BasicNote selectedNote = notesCtrl.notesList.getSelectionModel().getSelectedItem();
                assertNotNull(selectedNote, "Selected note should not be null");
                assertEquals("Note3", selectedNote.getTitle());
            } finally {
                latch.countDown();
            }
        });
        latch.await();
    }

    @Test
    void testRefreshNotesList() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                notesCtrl.notesList.getItems().clear();

                notesCtrl.refreshNotesList();

                ObservableList<BasicNote> refreshedNotes = notesCtrl.notesList.getItems();
                assertEquals(3, refreshedNotes.size());
            } finally {
                latch.countDown();
            }
        });
        latch.await();
    }
}




