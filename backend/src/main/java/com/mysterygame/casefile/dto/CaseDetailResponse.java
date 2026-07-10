package com.mysterygame.casefile.dto;

import java.util.List;

public record CaseDetailResponse(
    CaseFileResponse caseInfo,
    List<CaseImageResponse> images,
    List<SuspectResponse> suspects
) {
}
