package com.mysterygame.submission.dto;

import java.time.LocalDateTime;

public record SubmissionHistoryResponse(
    Long id,
    String caseSlug,
    String nickname,
    boolean isCorrect,
    int usedHintCount,
    int wrongAttemptCount,
    int elapsedSeconds,
    LocalDateTime submittedAt,
    boolean isRanked
) {
}
