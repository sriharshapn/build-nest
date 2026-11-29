package com.homebuild.backend.dto;

import java.util.List;

public class ProfessionalRecommendationResponse {
    private int matchScore;
    private List<String> matchReasons;
    private ProfessionalResponse professional;

    public ProfessionalRecommendationResponse() {}

    public ProfessionalRecommendationResponse(int matchScore, List<String> matchReasons, ProfessionalResponse professional) {
        this.matchScore = matchScore;
        this.matchReasons = matchReasons;
        this.professional = professional;
    }

    public int getMatchScore() { return matchScore; }
    public void setMatchScore(int matchScore) { this.matchScore = matchScore; }
    public List<String> getMatchReasons() { return matchReasons; }
    public void setMatchReasons(List<String> matchReasons) { this.matchReasons = matchReasons; }
    public ProfessionalResponse getProfessional() { return professional; }
    public void setProfessional(ProfessionalResponse professional) { this.professional = professional; }
}
