package com.systemdesign.websocket;

import org.springframework.web.server.WebSession;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChatWebSocketHandler extends TextWebSocketHandler {
    private static final Map<String , WebSocketSession> userSessions = new ConcurrentHashMap<>() ;

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session){
        System.out.println("New connection established :: " + session.getId());
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {

        Map<String, String> payload =
                mapper.readValue(message.getPayload(), Map.class);

        System.out.println("📩 Received payload: " + payload);
        System.out.println("👥 Active users: " + userSessions.keySet());

        String type = payload.get("type");

        if ("REGISTER".equals(type)) {
            String userId = payload.get("userId");

            if (userId == null) {
                System.out.println("❌ userId is null");
                return;
            }

            userSessions.put(userId, session);
            System.out.println("✅ Registered user: " + userId);
            return;
        }

        if ("CHAT".equals(type)) {
            String toUser = payload.get("to");
            String msg = payload.get("message");

            WebSocketSession targetSession = userSessions.get(toUser);

            if (targetSession == null) {
                System.out.println("❌ Target user NOT FOUND: " + toUser);
                return;
            }

            if (targetSession.isOpen()) {
                targetSession.sendMessage(
                        new TextMessage("Your message :: " + msg)
                );
                System.out.println("📤 Message sent to " + toUser);
            }
        }
    }


    public void afterConnectionClosed(WebSocketSession session, CloseStatus status){
        userSessions.values().remove(session) ;
        System.out.println("Connection closed :: " + session.getId());
    }

}















