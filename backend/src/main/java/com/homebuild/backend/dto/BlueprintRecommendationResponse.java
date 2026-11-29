package com.homebuild.backend.dto;

import com.homebuild.backend.entity.Blueprint;
import java.util.List;

public class BlueprintRecommendationResponse {
    private int matchScore;
    private List<String> matchReasons;
    private Blueprint blueprint;

    public BlueprintRecommendationResponse() {}

    public BlueprintRecommendationResponse(int matchScore, List<String> matchReasons, Blueprint blueprint) {
        this.matchScore = matchScore;
        this.matchReasons = matchReasons;
        this.blueprint = blueprint;
    }

    public int getMatchScore() { return matchScore; }
    public void setMatchScore(int matchScore) { this.matchScore = matchScore; }
    public List<String> getMatchReasons() { return matchReasons; }
    public void setMatchReasons(List<String> matchReasons) { this.matchReasons = matchReasons; }
    public Blueprint getBlueprint() { return blueprint; }
    public void setBlueprint(Blueprint blueprint) { this.blueprint = blueprint; }
}
