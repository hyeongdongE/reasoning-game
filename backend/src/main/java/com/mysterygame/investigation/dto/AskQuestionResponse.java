package com.mysterygame.investigation.dto;

import java.util.List;

public record AskQuestionResponse(
    String answer,
    String questionType,
    boolean consumedQuestion,
    int usedQuestionCount,
    int questionLimit,
    List<AskMatchedItemResponse> matchedItems
) {
}
