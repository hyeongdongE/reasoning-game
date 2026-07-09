package com.mysterygame.submission.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SubmitRequest(
    @NotBlank String playerToken,
    @NotBlank @Size(min = 2, max = 12) String nickname,
    @NotNull Long culpritOptionId,
    @NotNull Long methodOptionId,
    @NotNull Long motiveOptionId,
    @NotNull Long evidenceOptionId,
    @Min(0) int usedHintCount
) {
}
