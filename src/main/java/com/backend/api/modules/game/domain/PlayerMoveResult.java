package com.backend.api.modules.game.domain;

import com.backend.api.modules.game.domain.Player;

public record PlayerMoveResult(PlayerMoveStatus status, Player player) {
}
