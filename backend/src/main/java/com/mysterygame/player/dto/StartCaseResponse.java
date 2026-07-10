package com.mysterygame.player.dto;

import java.time.LocalDateTime;

public record StartCaseResponse(
    String slug,
    String playerToken,
    String nickname,
    LocalDateTime startedAt,
    int usedQuestionCount,
    int questionLimit
) {
}
