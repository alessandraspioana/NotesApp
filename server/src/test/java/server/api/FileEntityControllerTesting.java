package server.api;

import commons.FileEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import server.database.FileEntityRepository;
import server.database.NoteRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
@Nested
@SpringBootTest
@AutoConfigureMockMvc
public class FileEntityControllerTesting {


        @Autowired
        private FileEntityRepository fileEntityRepository;

        @Autowired
        private NoteRepository noteRepository;

        private FileEntityController controller;

        @BeforeEach
        void setUp() {
            fileEntityRepository.deleteAll();
            noteRepository.deleteAll();
            controller = new FileEntityController(fileEntityRepository, noteRepository);
        }



        @Test
        void testStoreFile_NoteNotFound() throws Exception {
            FileEntity file = new FileEntity();
            file.setName("example.txt");
            file.setType("text/plain");
            file.setContent("Hello World".getBytes());

            ResponseEntity<FileEntity> response = controller.storeFile("1Note1", file);
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        }



        @Test
        void testGetFile_NotFound() {
            ResponseEntity<byte[]> response = controller.getFile("1Note1", "nonexistent.txt");
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        }




        @Test
        void testDeleteFile_NotFound() {
            ResponseEntity<String> response = controller.deleteFile("1Note1", "nonexistent.txt");
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        }



        @Test
        void testRenameFile_NotFound() {
            ResponseEntity<String> response = controller.renameFile("1Note1", "nonexistent.txt", "newname");
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        }


        @Test
        void testGetAllFiles_NoteNotFound() {
            List<FileEntity> files = controller.getAllFiles("NonExistentNote");
            assertNull(files);  // Expecting null because the note does not exist
        }


        @Test
        void testStoreFile_NoteRepositoryEmpty() throws Exception {
            FileEntity file = new FileEntity();
            file.setName("file.txt");
            file.setType("text/plain");
            file.setContent("Some content".getBytes());

            ResponseEntity<FileEntity> response = controller.storeFile("NonExistentNote", file);
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
            assertTrue(fileEntityRepository.findAll().isEmpty());
        }

        @Test
        void testGetFile_FileRepositoryEmpty() {
            ResponseEntity<byte[]> response = controller.getFile("NonExistentNote", "NonExistentFile");
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        }

        @Test
        void testDeleteFile_FileRepositoryEmpty() {
            ResponseEntity<String> response = controller.deleteFile("NonExistentNote", "NonExistentFile");
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        }

        @Test
        void testStoreFile_NoAssociatedNote() throws Exception {
            FileEntity file = new FileEntity();
            file.setName("file.txt");
            file.setType("text/plain");
            file.setContent("Orphaned content".getBytes());

            ResponseEntity<FileEntity> response = controller.storeFile("NonExistentNote", file);
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        }


    }

