package com.homebuild.backend.service.recommendation;

import com.homebuild.backend.dto.BlueprintRecommendationResponse;
import com.homebuild.backend.dto.BlueprintRequestDto;
import com.homebuild.backend.entity.Blueprint;

import java.util.List;

/**
 * Abstraction for blueprint recommendation logic.
 * Currently implemented with rule-based matching; can be replaced by an AI-based engine in the future.
 */
public interface BlueprintRecommendationEngine {
    List<BlueprintRecommendationResponse> recommend(BlueprintRequestDto request, List<Blueprint> candidates);
}
