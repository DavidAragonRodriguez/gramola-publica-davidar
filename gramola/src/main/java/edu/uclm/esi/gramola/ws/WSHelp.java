package edu.uclm.esi.gramola.ws;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.json.JSONObject;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.BinaryMessage;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
public class WSHelp extends TextWebSocketHandler {

    private Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        System.out.println("Conexión establecida con el cliente: " + session.getId());
        sessions.put(session.getId(), session);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message)
            throws Exception {
        System.out.println("Mensaje recibido del cliente " + session.getId() + ": " + message.getPayload());
        // session.sendMessage(message); // Manda el mensaje de vuelta al cliente (echo)
        JSONObject jso = new JSONObject(message.getPayload());
        // Ejemplo de mensaje: {"action":"broadcast","message":"Hola a todos"}
        String action = jso.getString("action");
        String text = jso.getString("message");
        if (action.equals("broadcast")) {
            this.broadcast(text);
        }
    }

    private void broadcast(String text) {
        sessions.values().forEach(session -> {
            new Thread(() -> {
                try {
                    session.sendMessage(new TextMessage(text));
                } catch (Exception e) {
                    e.printStackTrace();
                    this.sessions.remove(session.getId());
                }
            }).start();
        });
    }

    @Override
    protected void handleBinaryMessage(WebSocketSession session, BinaryMessage message) {
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception)
            throws Exception {
    }
}
