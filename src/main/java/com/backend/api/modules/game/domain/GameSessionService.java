package com.backend.api.modules.game.domain;

import com.backend.api.modules.game.domain.Board;
import com.backend.api.modules.game.domain.Player;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class GameSessionService {
    private final Map<String, Player> players = new ConcurrentHashMap<>();
    private final Board board = new Board();

    public Player startPlayer(String sessionId) {
        Player player = new Player(sessionId);
        players.put(sessionId, player);
        return player;
    }

    public PlayerMoveResult movePlayer(String sessionId, double x, double y) {
        Player player = players.get(sessionId);
        if (player == null) {
            return new PlayerMoveResult(PlayerMoveStatus.PLAYER_NOT_FOUND, null);
        }

        player.setX(x);
        player.setY(y);

        if (isOutOfBounds(player)) {
            players.remove(sessionId);
            return new PlayerMoveResult(PlayerMoveStatus.PLAYER_DEAD, player);
        }

        return new PlayerMoveResult(PlayerMoveStatus.PLAYER_UPDATED, player);
    }

    public void removePlayer(String sessionId) {
        players.remove(sessionId);
    }

    public Collection<Player> getPlayers() {
        return players.values();
    }

    private boolean isOutOfBounds(Player player) {
        return player.getX() < board.getXmin()
                || player.getX() > board.getXmax()
                || player.getY() < board.getYmin()
                || player.getY() > board.getYmax();
    }
}
