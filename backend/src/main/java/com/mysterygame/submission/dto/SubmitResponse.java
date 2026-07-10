package com.mysterygame.submission.dto;

public record SubmitResponse(
    boolean isCorrect,
    boolean culpritCorrect,
    boolean motiveCorrect,
    int elapsedSeconds,
    int usedQuestionCount,
    boolean isRanked,
    String message
) {
}
