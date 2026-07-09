package com.mysterygame.ranking.dto;

import java.time.LocalDateTime;

public record RankingEntryResponse(
    int rank,
    String nickname,
    int elapsedSeconds,
    int usedHintCount,
    LocalDateTime submittedAt
) {
}
