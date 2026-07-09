package com.mysterygame.submission.dto;

public record SubmitResponse(
    boolean isCorrect,
    int elapsedSeconds,
    boolean isRanked,
    String message
) {
}
