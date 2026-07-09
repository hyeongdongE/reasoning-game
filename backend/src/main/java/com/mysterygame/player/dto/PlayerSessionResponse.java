package com.mysterygame.player.dto;

import java.time.LocalDateTime;

public record PlayerSessionResponse(
    Long id,
    String caseSlug,
    String nickname,
    LocalDateTime startedAt,
    LocalDateTime createdAt
) {
}
