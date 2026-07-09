package com.mysterygame.casefile.dto;

public record CaseImageResponse(
    Long id,
    String imageUrl,
    String title,
    int sortOrder
) {
}
