package com.backend.api.game.handler;

import com.backend.api.game.entity.Player;
import com.backend.api.modules.game.domain.GameSessionService;
import com.backend.api.modules.game.domain.PlayerMoveResult;
import com.backend.api.modules.game.domain.PlayerMoveStatus;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class GameHandler extends TextWebSocketHandler {

    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final GameSessionService gameSessionService;

    private final Logger logger = LoggerFactory.getLogger((GameHandler.class));

    public GameHandler(GameSessionService gameSessionService) {
        this.gameSessionService = gameSessionService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.put(session.getId(), session);
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) {
        String sessionId = session.getId();
        String payload = message.getPayload();
        JSONObject json = new JSONObject(payload);
        String type = json.getString("type");

        // Broadcast it to all other players
        switch (type) {
            case "player-start" -> {
                gameSessionService.startPlayer(sessionId);
                send(session, new JSONObject().put("type", "player-connected").put("id", sessionId));
            }

            case "player-move" -> {
                double x = json.getDouble("x");
                double y = json.getDouble("y");
                PlayerMoveResult result = gameSessionService.movePlayer(sessionId, x, y);

                if (result.status() == PlayerMoveStatus.PLAYER_NOT_FOUND) {
                    return;
                }

                if (result.status() == PlayerMoveStatus.PLAYER_DEAD) {
                    removePlayer(sessionId);
                    send(session, new JSONObject().put("type", "player-dead"));
                } else {
                    broadcastPlayerUpdate(result.player());
                }
            }

            case "player-dead" -> {
                removePlayer(sessionId);
                broadcast(new JSONObject().put("type", "player-dead").put("id", sessionId));
            }
            case "request-existing-players" -> {
                send(session, new JSONObject().put("type", "existing-players").put("players", gameSessionService.getPlayers()));
            }
            case "ping" -> {
                Long timestamp = json.getLong("timestamp");
                send(session, new JSONObject().put("type", "pong").put("timestamp", timestamp));
            }

        }
    }

    private void removePlayer(String sessionId) {
        gameSessionService.removePlayer(sessionId);
        sessions.remove(sessionId);
        broadcast(new JSONObject().put("type", "player-removed").put("id", sessionId));
    }

    private void broadcastPlayerUpdate(Player p) {
        JSONObject msg = new JSONObject()
                .put("type", "player-update")
                .put("id", p.getSessionId())
                .put("x", p.getX())
                .put("y", p.getY());

        broadcast(msg);
    }

    private void broadcast(JSONObject msg) {
        sessions.values().forEach(s -> {
            try {
                if (s.isOpen()) {
                    synchronized (s) {
                        s.sendMessage(new TextMessage(msg.toString()));
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    private void send(WebSocketSession session, JSONObject msg) {
        try {
            if (session.isOpen()) {
                synchronized (session) {
                    logger.info(msg.toString());
                    session.sendMessage(new TextMessage(msg.toString()));
                }
            }
        } catch (IOException e) {
            logger.info("failed to send message");
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String sessionId = session.getId();
        this.removePlayer(sessionId);
    }
}
