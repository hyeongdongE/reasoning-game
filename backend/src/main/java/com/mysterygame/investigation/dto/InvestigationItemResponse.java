package com.mysterygame.investigation.dto;

public record InvestigationItemResponse(
    String category,
    String target,
    String title,
    String answer,
    String importance,
    Integer spoilerLevel,
    String judgementRisk
) {
}
