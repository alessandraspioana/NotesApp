package client.utils;

import client.scenes.NotesCtrl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import commons.BasicNote;
import commons.Note;
import commons.WSMessage;
import jakarta.inject.Inject;
import jakarta.persistence.Basic;
import jakarta.websocket.ContainerProvider;
import jakarta.websocket.DeploymentException;
import jakarta.websocket.WebSocketContainer;
import javafx.application.Platform;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.prefs.Preferences;

public class SynchronizationControl {

    private WebSocketContainer container;
    private WebSocketClient client;
    private ObjectMapper objectMapper = new ObjectMapper();
    private NotesCtrl notesCtrl;

    @Inject
    public SynchronizationControl() throws URISyntaxException, DeploymentException, IOException {
        this.container = ContainerProvider.getWebSocketContainer();
        this.client = new WebSocketClient();
        Preferences prefs = Preferences.userNodeForPackage(NotesCtrl.class);
        String serveraddress = prefs.get("server", "://localhost:8080/");
        URI uri = new URI("ws"+serveraddress+"ws");
        container.connectToServer(client, uri);
        client.addMessageHandler(c -> receiveNote(c));
        //System.out.println(this);
        //System.out.println(this);
    }

    public void initialize(NotesCtrl notesCtrl) {
        this.notesCtrl = notesCtrl;
    }

    public Void receiveNote(String message) {
        try {
            WSMessage m = objectMapper.readValue(message, WSMessage.class);
            if (m.type()==0) {
                BasicNote note = m.note();
                Platform.runLater(() -> {
                    notesCtrl.nosaving = true;
                    for (BasicNote i : notesCtrl.notesList.getItems()) {
                        if (i.id == note.id) {
                            notesCtrl.notesList.getItems().set(notesCtrl.notesList.getItems().indexOf(i), note);
                            notesCtrl.rerender();
                        }
                    }
                    notesCtrl.nosaving = false;
                });
            } else if (m.type()==1) {
                BasicNote note = m.note();
                Platform.runLater(() -> {
                    for (BasicNote i : notesCtrl.notesList.getItems()) {
                        if (i.id == note.id) {
                            notesCtrl.nosaving = true;
                            notesCtrl.notesList.getItems().remove(note);
                            if (i.id==notesCtrl.currentNote.id) {
                                if (!notesCtrl.notesList.getItems().isEmpty()) {
                                    notesCtrl.notesList.getSelectionModel().selectFirst(); // Automatically select the first note if available
                                }
                            }
                            notesCtrl.rerender();
                            notesCtrl.nosaving = false;
                        }
                    }
                });
            } else if (m.type()==2) {
                BasicNote note = m.note();
                Platform.runLater(() -> {
                    notesCtrl.notesList.getItems().add(note);
                });
            }
        } catch(Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void sendNote(BasicNote note) {
        try {
            WSMessage m = new WSMessage(0, note.getID(), note);
            String jsonCommand = objectMapper.writeValueAsString(m);
            client.sendMessage(jsonCommand);
            //System.out.println(jsonCommand);
            //System.out.println(this);

        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    public void broadcastDelete(BasicNote note) {
        try {
            WSMessage m = new WSMessage(1, note.getID(), note);
            String jsonCommand = objectMapper.writeValueAsString(m);
            client.sendMessage(jsonCommand);
            //System.out.println(jsonCommand);
            //System.out.println(this);

        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    public void broadcastCreate(BasicNote note) {
        try {
            WSMessage m = new WSMessage(2, note.getID(), note);
            String jsonCommand = objectMapper.writeValueAsString(m);
            client.sendMessage(jsonCommand);
            //System.out.println(jsonCommand);
            //System.out.println(this);

        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    public void subscribeToNotesCollection(BasicNote note) {
        try {
            WSMessage m = new WSMessage(32, 0, note);
            String jsonCommand = objectMapper.writeValueAsString(m);
            client.sendMessage(jsonCommand);
            //System.out.println(jsonCommand);
            //System.out.println(this);

        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    public void subscribeToEverything() {
        try {
            WSMessage m = new WSMessage(33, 0, null);
            String jsonCommand = objectMapper.writeValueAsString(m);
            client.sendMessage(jsonCommand);
            //System.out.println(jsonCommand);
            //System.out.println(this);

        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

}
