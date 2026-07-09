package com.mysterygame.casefile.dto;

import java.util.List;
import java.util.Map;

public record CaseDetailResponse(
    CaseFileResponse caseInfo,
    List<CaseImageResponse> images,
    List<SuspectResponse> suspects,
    List<ClueResponse> clues,
    Map<String, List<AnswerOptionResponse>> answerOptions
) {
}
