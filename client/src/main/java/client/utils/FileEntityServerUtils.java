package client.utils;

import commons.FileEntity;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.springframework.web.multipart.MultipartFile;

import javax.print.attribute.standard.Media;
import java.awt.*;
import java.net.InetAddress;
import java.net.UnknownHostException;

import java.util.ArrayList;
import java.util.List;

public class FileEntityServerUtils {

    private String serverAddress;

    /**
     * Constructor method for FileEntityServerUtils
     * Initializes server address
     */
    public FileEntityServerUtils() {
        this.serverAddress = getServerAddress();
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
     */
    public void storeFileEntity(String noteName, FileEntity file) {
        try {
            Response response = ClientBuilder.newClient()
                    .target(serverAddress + "api/files/" + noteName)
                    .request(MediaType.APPLICATION_JSON)
                    .put(Entity.entity(file, MediaType.APPLICATION_JSON));

            if(response.getStatus() == 201) {
                System.out.println("File stored successfully");
            } else {
                System.out.println("File store failed" + '\n'
                                    + "Status: " + response.getStatus() + '\n');
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * this method deletes a file from the repository
     * @param noteName the name of the note the file is associated with
     * @param file the file that is being deleted
     */
    public void deleteFileEntity(String noteName, FileEntity file) {
        try {
            Response response = ClientBuilder.newClient()
                    .target(serverAddress + "api/files/" + noteName + "/data/" + file.getName())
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
     * @param noteName the name of the note the files are being retrieved from
     * @return an arraylist with all files
     */
    public List<FileEntity> getFilesFromNote(String noteName) {
        List<FileEntity> files = new ArrayList<>();
        try {
            Response response = ClientBuilder.newClient()
                    .target(serverAddress + "/" + noteName)
                    .request(MediaType.APPLICATION_JSON)
                    .get();

            if(response.getStatus() == 200) {
                files = response.readEntity(new GenericType<List<FileEntity>>() {});
                System.out.println("Files from note " + noteName);
            } else {
                System.out.println("Files from note " + noteName + " failed");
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
            Response response = ClientBuilder.newClient()
                    .target(serverAddress)
                    .path("api/files/" + noteName + "/data/" + oldName)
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
