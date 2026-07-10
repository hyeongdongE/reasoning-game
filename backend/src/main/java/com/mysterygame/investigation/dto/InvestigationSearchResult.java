package com.mysterygame.investigation.dto;

import com.mysterygame.investigation.entity.InvestigationItem;
import java.util.List;

public record InvestigationSearchResult(
    boolean found,
    String answer,
    List<InvestigationItem> items
) {
    public static InvestigationSearchResult notFound(String answer) {
        return new InvestigationSearchResult(false, answer, List.of());
    }
}
