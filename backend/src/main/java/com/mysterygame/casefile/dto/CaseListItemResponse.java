package com.mysterygame.casefile.dto;

public record CaseListItemResponse(
    String slug,
    String title,
    String summary,
    String difficulty,
    int suspectCount,
    int clueCount,
    String status,
    String thumbnailImageUrl
) {
}
