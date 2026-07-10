package com.mysterygame.investigation.dto;

import com.mysterygame.investigation.model.QuestionType;

public record QuestionClassificationResult(
    QuestionType questionType,
    String reason
) {
    public boolean isAnswerBlocked() {
        return questionType == QuestionType.JUDGEMENT_REQUEST
            || questionType == QuestionType.DIRECT_ANSWER_REQUEST;
    }

    public boolean isSearchable() {
        return questionType == QuestionType.MATERIAL_REQUEST
            || questionType == QuestionType.COMPARISON_REQUEST;
    }
}
