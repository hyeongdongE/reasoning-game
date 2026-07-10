package com.mysterygame.investigation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InvestigationQuestionRequest(
    @NotBlank String playerToken,
    @Size(max = 12) String nickname,
    @NotBlank @Size(max = 200) String question
) {
}
