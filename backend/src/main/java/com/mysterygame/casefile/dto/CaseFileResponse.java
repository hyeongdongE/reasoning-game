package com.mysterygame.casefile.dto;

import java.time.LocalDateTime;

public record CaseFileResponse(
    Long id,
    String slug,
    String title,
    String summary,
    String difficulty,
    int suspectCount,
    int clueCount,
    String status,
    LocalDateTime openedAt,
    LocalDateTime revealedAt,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
