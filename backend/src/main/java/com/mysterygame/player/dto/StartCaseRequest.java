package com.mysterygame.player.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StartCaseRequest(
    @NotBlank String playerToken,
    @NotBlank @Size(min = 2, max = 12) String nickname
) {
}
