package com.mysterygame.investigation.dto;

import java.util.List;

public record InvestigationAnswerResponse(
    String questionType,
    boolean blocked,
    String message,
    List<InvestigationItemResponse> items,
    int usedQuestionCount
) {
}
