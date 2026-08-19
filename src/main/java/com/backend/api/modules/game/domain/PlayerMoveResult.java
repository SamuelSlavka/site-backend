package com.backend.api.modules.game.domain;

import com.backend.api.game.entity.Player;

public record PlayerMoveResult(PlayerMoveStatus status, Player player) {
}
