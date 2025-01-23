package client.utils;

import commons.Note;
import jakarta.websocket.*;
import org.springframework.web.socket.TextMessage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

@ClientEndpoint
public class WebSocketClient {

    private Session session;
    private List<Function<String, Void>> listeners = new ArrayList<>();

    @OnOpen
    public void onOpen(Session session) {
        this.session = session;
        System.out.println("Connected to server");
        sendMessage("Hi");
    }

    @OnMessage
    public void onMessage(String s) {
        System.out.println("Messages are received: " + s);
        listeners.forEach(listeners -> listeners.apply(s));
    }

    @OnClose
    public void onClose(Session session, CloseReason closeReason) {
        System.out.println("Disconnected from Server: " + closeReason);
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        System.err.println("Error: " + throwable.getMessage());
    }

    public void sendMessage(String message) {
        if (session != null && session.isOpen()) {
            session.getAsyncRemote().sendText(message);
        }
        else {
            System.out.println("Session is not open, cannot send messages.");
        }
    }

    public void addMessageHandler(Function<String, Void> messageHandler) {
        listeners.add(messageHandler);
    }
}
