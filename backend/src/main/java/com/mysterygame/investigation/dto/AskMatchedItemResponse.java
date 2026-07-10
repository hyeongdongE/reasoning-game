package com.mysterygame.investigation.dto;

public record AskMatchedItemResponse(
    Long id,
    String title,
    String category,
    String target
) {
}
