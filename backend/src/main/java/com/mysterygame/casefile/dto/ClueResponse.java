package com.mysterygame.casefile.dto;

public record ClueResponse(
    Long id,
    String title,
    String description,
    int sortOrder
) {
}
