package com.mysterygame.casefile.dto;

public record AnswerOptionResponse(
    Long id,
    String category,
    String label,
    String value,
    int sortOrder
) {
}
