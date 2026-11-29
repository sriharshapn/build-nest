package com.homebuild.backend.service.recommendation;

import com.homebuild.backend.dto.BlueprintRecommendationResponse;
import com.homebuild.backend.dto.BlueprintRequestDto;
import com.homebuild.backend.entity.Blueprint;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class RuleBasedBlueprintRecommendationEngine implements BlueprintRecommendationEngine {

    @Override
    public List<BlueprintRecommendationResponse> recommend(BlueprintRequestDto request, List<Blueprint> candidates) {
        List<BlueprintRecommendationResponse> results = new ArrayList<>();

        double requestedArea = request.getTotalPlotAreaSqFt() != null
                ? request.getTotalPlotAreaSqFt()
                : request.getPlotLengthFt() * request.getPlotWidthFt();

        for (Blueprint bp : candidates) {
            int score = 0;
            List<String> reasons = new ArrayList<>();

            // 1. Plot dimensions / area compatibility (up to 25 points)
            double bpPlotArea = bp.getPlotLengthFt() * bp.getPlotWidthFt();
            double areaRatio = Math.min(bpPlotArea, requestedArea) / Math.max(bpPlotArea, requestedArea);
            if (bpPlotArea <= requestedArea * 1.15 && areaRatio >= 0.85) {
                score += 25;
                reasons.add("Matches your plot dimensions (" + bp.getPlotDimensions() + ")");
            } else if (bpPlotArea <= requestedArea * 1.25 && areaRatio >= 0.65) {
                score += 15;
                reasons.add("Compatible plot size (" + bp.getPlotDimensions() + ")");
            }

            // 2. Bedrooms match (up to 20 points)
            if (bp.getBedrooms().equals(request.getBedrooms())) {
                score += 20;
                reasons.add("Exact match for " + bp.getBedrooms() + " bedrooms");
            } else if (Math.abs(bp.getBedrooms() - request.getBedrooms()) == 1) {
                score += 10;
                reasons.add("Close bedroom count (" + bp.getBedrooms() + " bedrooms)");
            }

            // 3. Bathrooms match (up to 10 points)
            if (bp.getBathrooms().equals(request.getBathrooms())) {
                score += 10;
                reasons.add("Exact match for " + bp.getBathrooms() + " bathrooms");
            } else if (bp.getBathrooms() >= request.getBathrooms()) {
                score += 6;
                reasons.add("Meets minimum bathroom requirement");
            }

            // 4. Floors match (up to 15 points)
            if (bp.getFloors().equals(request.getFloors())) {
                score += 15;
                reasons.add("Matches " + bp.getFloors() + " floor(s)");
            } else if (Math.abs(bp.getFloors() - request.getFloors()) == 1) {
                score += 7;
            }

            // 5. Budget compatibility (up to 15 points)
            if (bp.getEstimatedCost().compareTo(request.getBudget()) <= 0) {
                score += 15;
                reasons.add("Within your budget of ₹" + request.getBudget());
            } else if (bp.getEstimatedCost().doubleValue() <= request.getBudget().doubleValue() * 1.15) {
                score += 8;
                reasons.add("Slightly above budget (within 15%)");
            }

            // 6. Architectural style & optional preferences (up to 15 points)
            if (request.getPreferredArchitecturalStyle() != null
                    && !request.getPreferredArchitecturalStyle().isBlank()
                    && bp.getArchitecturalStyle().equalsIgnoreCase(request.getPreferredArchitecturalStyle())) {
                score += 10;
                reasons.add("Matches " + bp.getArchitecturalStyle() + " architectural style");
            }

            if (request.getPreferredOrientation() != null
                    && !request.getPreferredOrientation().isBlank()
                    && bp.getPreferredOrientation() != null
                    && bp.getPreferredOrientation().equalsIgnoreCase(request.getPreferredOrientation())) {
                score += 5;
                reasons.add("Matches " + bp.getPreferredOrientation() + " facing orientation");
            }

            if (score > 0) {
                results.add(new BlueprintRecommendationResponse(Math.min(score, 100), reasons, bp));
            }
        }

        results.sort(Comparator.comparingInt(BlueprintRecommendationResponse::getMatchScore).reversed());
        return results.stream().limit(5).toList();
    }
}
