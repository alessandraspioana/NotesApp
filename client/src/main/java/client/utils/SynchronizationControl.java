package client.utils;

import client.scenes.NotesCtrl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import commons.BasicNote;
import commons.Note;
import jakarta.inject.Inject;
import jakarta.websocket.ContainerProvider;
import jakarta.websocket.DeploymentException;
import jakarta.websocket.WebSocketContainer;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

public class SynchronizationControl {

    private WebSocketContainer container;
    private WebSocketClient client;
    private ObjectMapper objectMapper = new ObjectMapper();
    private NotesCtrl notesCtrl;

    @Inject
    public SynchronizationControl() {
        this.container = ContainerProvider.getWebSocketContainer();
        this.client = new WebSocketClient();
        System.out.println(this);
    }

    public void initialize(NotesCtrl notesCtrl) throws URISyntaxException, DeploymentException, IOException {
        this.notesCtrl = notesCtrl;
        URI uri = new URI("ws://localhost:8080/ws");
        container.connectToServer(client, uri);
        client.addMessageHandler(c -> receiveNote(c));
        System.out.println(this);
    }

    public Void receiveNote(String message) {
        try {
            BasicNote note = objectMapper.readValue(message, BasicNote.class);
            if(notesCtrl.getCurrentNote().getID() == note.getID()) {
                notesCtrl.setTextArea(note.getContent());
            }
        } catch(Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void sendNote(BasicNote note) {
        try {
            String jsonCommand = objectMapper.writeValueAsString(note);
            client.sendMessage(jsonCommand);
            System.out.println(jsonCommand);
            System.out.println(this);

        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }


}
