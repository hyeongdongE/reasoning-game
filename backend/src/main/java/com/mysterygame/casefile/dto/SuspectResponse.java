package com.mysterygame.casefile.dto;

public record SuspectResponse(
    Long id,
    String name,
    String role,
    String description,
    String firstStatement,
    String suspiciousPoint,
    int sortOrder
) {
}
