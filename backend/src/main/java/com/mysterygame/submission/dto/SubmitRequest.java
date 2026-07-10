package com.mysterygame.submission.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SubmitRequest(
    @NotBlank String playerToken,
    @NotBlank @Size(min = 2, max = 12) String nickname,
    @NotBlank @Size(max = 100) String culpritText,
    @NotBlank @Size(max = 1000) String motiveText
) {
}
