package com.homebuild.backend.service.recommendation;

import com.homebuild.backend.dto.ProfessionalRecommendationRequest;
import com.homebuild.backend.dto.ProfessionalRecommendationResponse;
import com.homebuild.backend.entity.Professional;

import java.util.List;

/**
 * Abstraction for matching construction professionals to user requirements.
 * Currently rule-based; can be replaced with an AI matching engine in the future.
 */
public interface ProfessionalRecommendationEngine {
    List<ProfessionalRecommendationResponse> recommend(ProfessionalRecommendationRequest request, List<Professional> candidates);
}
