package server.websocket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import commons.BasicNote;
import commons.Collection;
import commons.WSMessage;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.*;
import java.util.concurrent.ExecutionException;

public class WebSocketHandler extends TextWebSocketHandler {

    private List<WebSocketSession> sessions = new ArrayList<>();
    private Map<String, Long> clientSubscriptons = new HashMap<>();
    private Set<String> clientsWithAllSelected = new HashSet<>();
    private ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        System.out.println("Connection established: " + session.getId());
        if(!sessions.contains(session)) {
            sessions.add(session);
        }
    }

    private boolean isInterested(String client, BasicNote note) {
        return clientsWithAllSelected.contains(client) || (Objects.equals(clientSubscriptons.get(client), note.getIdOfCollection()));
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws JsonProcessingException {
        //System.out.println("Message received: " + message.getPayload() + " from session: " + session.getId());
        WSMessage m = objectMapper.readValue(message.getPayload(), WSMessage.class);

        if (m.type() == 33) {
            clientSubscriptons.remove(session.getId());
            clientsWithAllSelected.removeAll(Collections.singleton(session.getId()));
            clientsWithAllSelected.add(session.getId());
        } else if (m.type() == 32) {
            BasicNote note = m.note();
            clientSubscriptons.remove(session.getId());
            clientsWithAllSelected.removeAll(Collections.singleton(session.getId()));
            clientSubscriptons.put(session.getId(), note.getIdOfCollection());
        } else {
            BasicNote note = m.note();
            for (WebSocketSession webSocketSession : sessions) {
                if (!isInterested(webSocketSession.getId(), note)) {
                    continue;
                }
                if (webSocketSession.isOpen() && !webSocketSession.getId().equals(session.getId())) {
                    try {
                        webSocketSession.sendMessage(message);
                    } catch (Exception e) {
                        System.err.println("Error while sending message to session: " + webSocketSession.getId());
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        System.out.println("Connection closed: " + session.getId());
        sessions.remove(session);
    }
}
