package com.homebuild.backend.service.recommendation;

import com.homebuild.backend.dto.InteriorRecommendationRequest;
import com.homebuild.backend.dto.InteriorRecommendationResponse;
import com.homebuild.backend.entity.InteriorDesign;

import java.util.List;

/**
 * Abstraction for interior design recommendation logic.
 * Currently rule-based; designed to be swapped with an AI visualization/recommendation engine later.
 */
public interface InteriorRecommendationEngine {
    List<InteriorRecommendationResponse> recommend(InteriorRecommendationRequest request, List<InteriorDesign> candidates);
}
