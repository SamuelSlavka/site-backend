package com.backend.api.modules.game.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameSessionServiceTest {
    private final GameSessionService service = new GameSessionService();

    @Test
    void returnsNotFoundWhenMovingUnknownPlayer() {
        PlayerMoveResult result = service.movePlayer("missing", 10, 10);
        assertEquals(PlayerMoveStatus.PLAYER_NOT_FOUND, result.status());
    }

    @Test
    void returnsUpdatedWhenMoveIsInBounds() {
        service.startPlayer("p1");
        PlayerMoveResult result = service.movePlayer("p1", 1000, 200);
        assertEquals(PlayerMoveStatus.PLAYER_UPDATED, result.status());
    }

    @Test
    void returnsDeadWhenMoveIsOutOfBounds() {
        service.startPlayer("p2");
        PlayerMoveResult result = service.movePlayer("p2", 99999, 99999);
        assertEquals(PlayerMoveStatus.PLAYER_DEAD, result.status());
    }
}
