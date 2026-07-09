package com.mysterygame.casefile.model;

public record ScenarioAnswer(
    String suspect,
    String method,
    String motive,
    String evidence
) {
    public boolean matches(String suspectId, String methodId, String motiveId, String evidenceId) {
        return suspect.equals(suspectId)
            && method.equals(methodId)
            && motive.equals(motiveId)
            && evidence.equals(evidenceId);
    }
}
