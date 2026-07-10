package com.mysterygame.ranking.dto;

import java.time.LocalDateTime;

public record RankingEntryResponse(
    int rank,
    String nickname,
    int elapsedSeconds,
    int usedQuestionCount,
    int usedHintCount,
    int wrongAttemptCount,
    LocalDateTime submittedAt
) {
}
