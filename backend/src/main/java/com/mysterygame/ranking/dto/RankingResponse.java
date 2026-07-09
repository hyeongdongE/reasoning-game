package com.mysterygame.ranking.dto;

import java.util.List;

public record RankingResponse(
    List<RankingEntryResponse> rankings
) {
}
