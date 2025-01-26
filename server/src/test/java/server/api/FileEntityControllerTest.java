package server.api;

import commons.BasicNote;
import commons.FileEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import server.database.FileEntityRepository;
import server.database.NoteRepository;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FileEntityController.class)
public class FileEntityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FileEntityRepository fileEntityRepository;

    @MockBean
    private NoteRepository noteRepository;

    @Test
    public void testGetFileSuccess() throws Exception {
        FileEntity file = new FileEntity("file1", "text/plain", "content".getBytes(), null);
        file.noteID = 1L;

        BasicNote mockNote = mock(BasicNote.class);
        when(noteRepository.findById(1L)).thenReturn(Optional.of(mockNote));
        when(mockNote.getTitle()).thenReturn("note1");
        when(fileEntityRepository.findAll()).thenReturn(List.of(file));

        mockMvc.perform(get("/api/files/note1/data/file1"))
                .andExpect(status().isOk())
                .andExpect(content().bytes("content".getBytes()));
    }

    @Test
    public void testGetFileNotFound() throws Exception {
        when(fileEntityRepository.findAll()).thenReturn(List.of());
        mockMvc.perform(get("/api/files/note1/data/file1"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testDeleteFileNotFound() throws Exception {
        when(fileEntityRepository.findAll()).thenReturn(List.of());
        mockMvc.perform(delete("/api/files/note1/data/file1"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testRenameFileNotFound() throws Exception {
        when(fileEntityRepository.findAll()).thenReturn(List.of());
        mockMvc.perform(post("/api/files/note1/data/file1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("\"newName\""))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testRenameFileBadRequest() throws Exception {
        mockMvc.perform(post("/api/files/note1/data/file1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testGetFileSuccessDifferentNoteAndFile() throws Exception {
        FileEntity file = new FileEntity("file2", "application/pdf", "pdf-content".getBytes(), null);
        file.noteID = 2L;

        BasicNote mockNote = mock(BasicNote.class);
        when(noteRepository.findById(2L)).thenReturn(Optional.of(mockNote));
        when(mockNote.getTitle()).thenReturn("note2");
        when(fileEntityRepository.findAll()).thenReturn(List.of(file));

        mockMvc.perform(get("/api/files/note2/data/file2"))
                .andExpect(status().isOk())
                .andExpect(content().bytes("pdf-content".getBytes()));
    }

    @Test
    public void testGetFileSuccessDifferentContentType() throws Exception {
        FileEntity file = new FileEntity("file3", "image/png", "image-content".getBytes(), null);
        file.noteID = 3L;

        BasicNote mockNote = mock(BasicNote.class);
        when(noteRepository.findById(3L)).thenReturn(Optional.of(mockNote));
        when(mockNote.getTitle()).thenReturn("note3");
        when(fileEntityRepository.findAll()).thenReturn(List.of(file));

        mockMvc.perform(get("/api/files/note3/data/file3"))
                .andExpect(status().isOk())
                .andExpect(content().bytes("image-content".getBytes()));
    }

    @Test
    public void testGetFileNotFoundDifferentNoteName() throws Exception {
        when(fileEntityRepository.findAll()).thenReturn(List.of());
        mockMvc.perform(get("/api/files/note3/data/file3"))
                .andExpect(status().isNotFound());
    }


    @Test
    public void testDeleteFileNotFoundDifferentNoteName() throws Exception {
        when(fileEntityRepository.findAll()).thenReturn(List.of());
        mockMvc.perform(delete("/api/files/note4/data/file4"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testRenameFileNotFoundDifferentNoteName() throws Exception {
        when(fileEntityRepository.findAll()).thenReturn(List.of());
        mockMvc.perform(post("/api/files/note4/data/file4")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("\"newFileName\""))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testRenameFileBadRequestEmptyContent() throws Exception {
        mockMvc.perform(post("/api/files/note1/data/file1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("  ")) // Spaces only
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testGetFileSuccessWithDifferentNoteAndFileName() throws Exception {
        FileEntity file = new FileEntity("differentFile", "application/json", "{\"key\":\"value\"}".getBytes(), null);
        file.noteID = 2L;

        BasicNote mockNote = mock(BasicNote.class);
        when(noteRepository.findById(2L)).thenReturn(Optional.of(mockNote));
        when(mockNote.getTitle()).thenReturn("differentNote");
        when(fileEntityRepository.findAll()).thenReturn(List.of(file));

        mockMvc.perform(get("/api/files/differentNote/data/differentFile"))
                .andExpect(status().isOk())
                .andExpect(content().bytes("{\"key\":\"value\"}".getBytes()));
    }

    @Test
    public void testGetFileSuccessWithBinaryContent() throws Exception {
        byte[] binaryContent = new byte[]{0x42, 0x24, 0x18};
        FileEntity file = new FileEntity("binaryFile", "application/octet-stream", binaryContent, null);
        file.noteID = 3L;

        BasicNote mockNote = mock(BasicNote.class);
        when(noteRepository.findById(3L)).thenReturn(Optional.of(mockNote));
        when(mockNote.getTitle()).thenReturn("binaryNote");
        when(fileEntityRepository.findAll()).thenReturn(List.of(file));

        mockMvc.perform(get("/api/files/binaryNote/data/binaryFile"))
                .andExpect(status().isOk())
                .andExpect(content().bytes(binaryContent));
    }

    @Test
    public void testGetFileSuccessWithSpecialCharactersInFileName() throws Exception {
        FileEntity file = new FileEntity("file_with_special@chars.txt", "text/plain", "special-content".getBytes(), null);
        file.noteID = 4L;

        BasicNote mockNote = mock(BasicNote.class);
        when(noteRepository.findById(4L)).thenReturn(Optional.of(mockNote));
        when(mockNote.getTitle()).thenReturn("specialNote");
        when(fileEntityRepository.findAll()).thenReturn(List.of(file));

        mockMvc.perform(get("/api/files/specialNote/data/file_with_special@chars.txt"))
                .andExpect(status().isOk())
                .andExpect(content().bytes("special-content".getBytes()));
    }

    @Test
    public void testGetFileSuccessWithLongFileName() throws Exception {
        String longFileName = "this_is_a_very_long_file_name_that_exceeds_typical_length_limits.txt";
        FileEntity file = new FileEntity(longFileName, "text/plain", "long-content".getBytes(), null);
        file.noteID = 5L;

        BasicNote mockNote = mock(BasicNote.class);
        when(noteRepository.findById(5L)).thenReturn(Optional.of(mockNote));
        when(mockNote.getTitle()).thenReturn("longNote");
        when(fileEntityRepository.findAll()).thenReturn(List.of(file));

        mockMvc.perform(get("/api/files/longNote/data/" + longFileName))
                .andExpect(status().isOk())
                .andExpect(content().bytes("long-content".getBytes()));
    }

    @Test
    public void testGetFileSuccessWithSpecialMimeType() throws Exception {
        FileEntity file = new FileEntity("specialFile", "application/vnd.ms-excel", "excel-content".getBytes(), null);
        file.noteID = 6L;

        BasicNote mockNote = mock(BasicNote.class);
        when(noteRepository.findById(6L)).thenReturn(Optional.of(mockNote));
        when(mockNote.getTitle()).thenReturn("excelNote");
        when(fileEntityRepository.findAll()).thenReturn(List.of(file));

        mockMvc.perform(get("/api/files/excelNote/data/specialFile"))
                .andExpect(status().isOk())
                .andExpect(content().bytes("excel-content".getBytes()));
    }

    @Test
    public void testGetFileSuccessWithEmptyContent() throws Exception {
        FileEntity file = new FileEntity("emptyFile", "text/plain", new byte[0], null);
        file.noteID = 7L;

        BasicNote mockNote = mock(BasicNote.class);
        when(noteRepository.findById(7L)).thenReturn(Optional.of(mockNote));
        when(mockNote.getTitle()).thenReturn("emptyNote");
        when(fileEntityRepository.findAll()).thenReturn(List.of(file));

        mockMvc.perform(get("/api/files/emptyNote/data/emptyFile"))
                .andExpect(status().isOk())
                .andExpect(content().bytes(new byte[0]));
    }

}

