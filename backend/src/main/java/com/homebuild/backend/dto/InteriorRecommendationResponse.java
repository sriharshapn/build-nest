package com.homebuild.backend.dto;

import com.homebuild.backend.entity.InteriorDesign;
import java.util.List;

public class InteriorRecommendationResponse {
    private int matchScore;
    private List<String> matchReasons;
    private InteriorDesign design;

    public InteriorRecommendationResponse() {}

    public InteriorRecommendationResponse(int matchScore, List<String> matchReasons, InteriorDesign design) {
        this.matchScore = matchScore;
        this.matchReasons = matchReasons;
        this.design = design;
    }

    public int getMatchScore() { return matchScore; }
    public void setMatchScore(int matchScore) { this.matchScore = matchScore; }
    public List<String> getMatchReasons() { return matchReasons; }
    public void setMatchReasons(List<String> matchReasons) { this.matchReasons = matchReasons; }
    public InteriorDesign getDesign() { return design; }
    public void setDesign(InteriorDesign design) { this.design = design; }
}
