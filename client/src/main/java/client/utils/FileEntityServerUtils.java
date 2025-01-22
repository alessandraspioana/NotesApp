package client.utils;

import client.services.NoteService;
import commons.BasicNote;
import commons.FileEntity;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.InetAddress;
import java.net.URLEncoder;
import java.net.UnknownHostException;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Singleton
public class FileEntityServerUtils {

    private String serverAddress;
    private NoteService noteService;

    /**
     * Constructor method for FileEntityServerUtils
     * Initializes server address
     * @param noteService methods for notes functionality
     */
    @Inject
    public FileEntityServerUtils(NoteService noteService) {
        this.serverAddress = getServerAddress();
        this.noteService = noteService;
    }

    /**
     * this method returns the local server address
     * @return the address
     */
    public String getServerAddress() {
        try {
            return "http://" + InetAddress.getLocalHost().getHostAddress() + ":8080/";
        } catch (UnknownHostException e) {
            System.out.println("Unknown host");
            return "";
        }
    }

    /**
     * this method stores a file in the repository
     * @param noteName the name of the note that the file is associated with
     * @param file the file itself
     * @return the created FileEntity
     */
    public FileEntity storeFileEntity(String noteName, FileEntity file) {
        try {
            String encodedTitle = URLEncoder.encode(noteName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            Response response = ClientBuilder.newClient()
                    .target(serverAddress + "api/files/" + encodedTitle)
                    .request(MediaType.APPLICATION_JSON)
                    .put(Entity.entity(file, MediaType.APPLICATION_JSON));

            System.out.println(file.getId());
            FileEntity res = response.readEntity(FileEntity.class);
            System.out.println(res.getId());
            return res;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * this method deletes a file from the repository
     * @param noteName the name of the note the file is associated with
     * @param file the file that is being deleted
     */
    public void deleteFileEntity(String noteName, FileEntity file) {
        try {
            String encodedTitle = URLEncoder.encode(noteName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            String encodedFilename = URLEncoder.encode(file.getName(), StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            Response response = ClientBuilder.newClient()
                    .target(serverAddress + "api/files/" + encodedTitle + "/data/" + encodedFilename)
                    .request(MediaType.APPLICATION_JSON)
                    .delete();

            if(response.getStatus() == 200) {
                System.out.println("File deleted successfully");
            } else {
                System.out.println("File delete failed" + '\n'
                        + "Status: " + response.getStatus() + '\n');
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * this method returns all the files from a note
     * @param note the note the files are being retrieved from
     * @return an arraylist with all files
     */
    public List<FileEntity> getFilesFromNote(BasicNote note) {
        List<FileEntity> files = new ArrayList<>();
        try {
            String encodedTitle = URLEncoder.encode(note.getTitle(), StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            Response response = ClientBuilder.newClient()
                    .target(serverAddress + "api/files/" + encodedTitle)
                    .request(MediaType.APPLICATION_JSON)
                    .get();

            if(response.getStatus() == 200) {
                files = response.readEntity(new GenericType<List<FileEntity>>() {});
                for (FileEntity i : files) {
                    i.setNote(note);
                }
                System.out.println("Files from note " + note.getTitle());
            } else {
                System.out.println("Files from note " + note.getTitle() + " failed");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return files;
    }

    /**
     * this method renames a file
     * @param noteName the name of the note the file is associated with
     * @param oldName the old name
     * @param newName the new name of the filee
     */
    public void renameFileEntity(String noteName, String oldName, String newName) {
        try {
            String encodedTitle = URLEncoder.encode(noteName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            String encodedOldName = URLEncoder.encode(oldName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            Response response = ClientBuilder.newClient()
                    .target(serverAddress)
                    .path("api/files/" + encodedTitle + "/data/" + encodedOldName)
                    .request(MediaType.APPLICATION_JSON)
                    .header("X-HTTP-Method-Override", "PATCH")
                    .post(Entity.entity(newName, MediaType.APPLICATION_JSON));

            //Handle the response

            if(response.getStatus() == 200) {
                System.out.println("File renamed successfully");
            } else {
                System.out.println("File rename failed" + '\n'
                        + "Status: " + response.getStatus() + '\n');
                System.out.println("Response Message: " + response.readEntity(String.class));
            }
        } catch (Exception e) {
            System.err.println("An error occured while renaming file: " + e.getMessage());
            e.printStackTrace();
        }
    }

}
