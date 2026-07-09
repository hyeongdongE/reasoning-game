package com.mysterygame.casefile.model;

import com.mysterygame.casefile.entity.ChoiceKey;
import java.util.List;
import java.util.Map;

public record CaseScenario(
    String id,
    String title,
    String subtitle,
    String location,
    String occurredAt,
    String difficulty,
    List<String> imagePaths,
    String briefing,
    List<String> clues,
    Map<ChoiceKey, List<ScenarioChoice>> choices,
    ScenarioAnswer answer
) {
}
