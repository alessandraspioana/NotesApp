package server.api;

import commons.BasicNote;
import commons.FileEntity;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import server.database.FileEntityRepository;
import server.database.NoteRepository;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/files")
public class FileEntityController {

    private final FileEntityRepository fileEntityRepository;

    private final NoteRepository noteRepository;

    /**
     * Constructor method for the controller for the file entities
     * @param fileEntityRepository the file entity repository
     * @param noteRepository the note repository
     */
    public FileEntityController(FileEntityRepository fileEntityRepository, NoteRepository noteRepository) {
        this.fileEntityRepository = fileEntityRepository;
        this.noteRepository = noteRepository;
    }

    /**
     * this method returns a file from a note
     * @param noteName the note's name
     * @param fileName the file's name
     * @return HTTP response indicating whether the file was retrieved or not
     */
    @GetMapping("/{noteName}/data/{fileName}")
    public ResponseEntity<byte[]> getFile(@PathVariable String noteName, @PathVariable String fileName) {
        Optional<FileEntity> file = fileEntityRepository.findAll()
                .stream()
                .filter(x -> (noteRepository.findById(x.noteID).get().id+noteRepository.findById(x.noteID).get().getTitle()).equals(noteName))
                .filter(x -> x.getName().equals(fileName))
                .findFirst();
        if(file.isPresent()) {
            return ResponseEntity.status(HttpStatus.OK).cacheControl(CacheControl.maxAge(15, TimeUnit.SECONDS)).contentType(MediaType
                    .parseMediaType(file.get().getType())).body(file.get().getContent());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    /**
     * this method stores a file in the file repository
     * @param noteName name of note the file is associated to
     * @param file the file itself
     * @return HTTP response indicating whether the file was successfully stored or not
     * @throws IOException exception thrown if the content doesn't exist
     */
    @PutMapping("/{noteName}")
    public ResponseEntity<FileEntity> storeFile(@PathVariable String noteName, @RequestBody FileEntity file) throws IOException {
        if(file == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        Optional<FileEntity> testFile = fileEntityRepository.findAll()
                .stream()
                .filter(x -> (noteRepository.findById(x.noteID).get().id+noteRepository.findById(x.noteID).get().getTitle()).equals(noteName))
                .filter(x -> x.getName().equals(file.getName()))
                .findFirst();

        if(testFile.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        Optional<BasicNote> note = noteRepository.findAll()
                .stream()
                .filter(x -> (x.id+x.getTitle()).equals(noteName))
                .findFirst();

        if(note.isPresent()) {
            file.setNote(note.get());
            note.get().addFileEntity(file);
            FileEntity res = fileEntityRepository.save(file);
            return ResponseEntity.ok(res);
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();

    }

    /**
     * this method return a list of all the files associated with a certain note
     * @param noteName the name of the note we are taking the files from
     * @return the list of all files
     */
    @GetMapping("/{noteName}")
    public List<FileEntity> getAllFiles(@PathVariable String noteName) {
        Optional<BasicNote> note = noteRepository.findAll()
                .stream()
                .filter(x -> (x.id+x.getTitle()).equals(noteName))
                .findFirst();

        if(note.isPresent()) {
            return note.get().getFileEntityList();
        }

        return null;
    }

    /**
     * this method deletes a file from the repository
     * @param noteName the name of the note which the file is associated to
     * @param fileName the name of the file that is being deleted
     * @return HTTP response indicating whether the file was successfully deleted or not
     */
    @DeleteMapping("/{noteName}/data/{fileName}")
    public ResponseEntity<String> deleteFile(@PathVariable String noteName, @PathVariable String fileName) {
        Optional<FileEntity> file = fileEntityRepository.findAll()
                .stream()
                .filter(x -> (noteRepository.findById(x.noteID).get().id+noteRepository.findById(x.noteID).get().getTitle()).equals(noteName))
                .filter(x -> x.getName().equals(fileName))
                .findFirst();

        if(file.isPresent()) {
            BasicNote note = noteRepository.getReferenceById(file.get().noteID);
            note.removeFileEntity(file.get());
            noteRepository.save(note);
            fileEntityRepository.delete(file.get());
            return ResponseEntity.status(HttpStatus.OK).body("File deleted successfully");
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("File not found");
    }

    /**
     * this method changes the name of a certain file
     * @param noteName the name of the note associated with the file
     * @param fileName the file itself
     * @param string the new title that the file is being given
     * @return HTTP response indicating whether the title has been changed correctly or not
     */
    @PostMapping("/{noteName}/data/{fileName}")
    public ResponseEntity<String> renameFile(@PathVariable String noteName, @PathVariable String fileName, @RequestBody String string) {
        if(string.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("File name cannot be blank");
        }

        Optional<FileEntity> file = fileEntityRepository.findAll()
                .stream()
                .filter(x -> (noteRepository.findById(x.noteID).get().id+noteRepository.findById(x.noteID).get().getTitle()).equals(noteName))
                .filter(x -> x.getName().equals(fileName))
                .findFirst();

        if(file.isPresent()) {
            String newTitle = string + "." +
                    file.get().getType().substring(file.get().getType().indexOf("/") + 1);
            file.get().setName(newTitle);
            fileEntityRepository.save(file.get());
            return ResponseEntity.status(HttpStatus.OK).body("File renamed successfully to " + newTitle);
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("File not found");
    }
}
