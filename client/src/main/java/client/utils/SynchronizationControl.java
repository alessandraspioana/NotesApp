package client.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import commons.BasicNote;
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

    @Inject
    public SynchronizationControl() {
        this.container = ContainerProvider.getWebSocketContainer();
        this.client = new WebSocketClient();
        System.out.println(this);
    }

    public void initialize() throws URISyntaxException, DeploymentException, IOException {
        URI uri = new URI("ws://localhost:8080/ws");
        container.connectToServer(client, uri);
        System.out.println(this);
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
