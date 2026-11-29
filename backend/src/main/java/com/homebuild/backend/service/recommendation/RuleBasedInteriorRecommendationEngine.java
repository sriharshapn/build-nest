package com.homebuild.backend.service.recommendation;

import com.homebuild.backend.dto.InteriorRecommendationRequest;
import com.homebuild.backend.dto.InteriorRecommendationResponse;
import com.homebuild.backend.entity.InteriorDesign;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class RuleBasedInteriorRecommendationEngine implements InteriorRecommendationEngine {

    @Override
    public List<InteriorRecommendationResponse> recommend(InteriorRecommendationRequest request, List<InteriorDesign> candidates) {
        List<InteriorRecommendationResponse> results = new ArrayList<>();

        for (InteriorDesign design : candidates) {
            int score = 0;
            List<String> reasons = new ArrayList<>();

            // 1. Room type (up to 30 points)
            if (design.getRoomType().equalsIgnoreCase(request.getRoomType())) {
                score += 30;
                reasons.add("Designed specifically for " + design.getRoomType());
            } else {
                continue; // Room type mismatch is filtered out for accuracy
            }

            // 2. Interior style (up to 20 points)
            if (request.getInteriorStyle() != null && !request.getInteriorStyle().isBlank()
                    && design.getInteriorStyle().equalsIgnoreCase(request.getInteriorStyle())) {
                score += 20;
                reasons.add("Matches " + design.getInteriorStyle() + " style");
            }

            // 3. Flooring type & colour (up to 25 points)
            if (request.getFlooringType() != null && !request.getFlooringType().isBlank()
                    && design.getFlooringType().equalsIgnoreCase(request.getFlooringType())) {
                score += 12;
                reasons.add("Matches " + design.getFlooringType() + " flooring");
            }
            if (request.getFlooringColour() != null && !request.getFlooringColour().isBlank()
                    && design.getFlooringColour().equalsIgnoreCase(request.getFlooringColour())) {
                score += 13;
                reasons.add("Pairs well with " + design.getFlooringColour() + " flooring colour");
            }

            // 4. Budget compatibility (up to 15 points)
            if (request.getBudget().compareTo(design.getMinBudget()) >= 0
                    && request.getBudget().compareTo(design.getMaxBudget()) <= 0) {
                score += 15;
                reasons.add("Fits within your budget (" + design.getBudgetRangeLabel() + ")");
            } else if (request.getBudget().doubleValue() >= design.getMinBudget().doubleValue() * 0.85) {
                score += 8;
                reasons.add("Close to your budget range");
            }

            // 5. Furniture, wall colour, woodwork & material keywords (up to 10 points)
            if (matchesKeyword(design.getFurnitureRecommendations(), request.getFurniturePreference())) {
                score += 5;
                reasons.add("Includes preferred furniture styling");
            }
            if (matchesKeyword(design.getWallPaintColours(), request.getWallColourPreference())
                    || matchesKeyword(design.getRecommendedMaterials(), request.getPreferredMaterials())
                    || matchesKeyword(design.getWoodworkDesign(), request.getWoodworkPreference())) {
                score += 5;
                reasons.add("Matches material/colour preferences");
            }

            results.add(new InteriorRecommendationResponse(Math.min(score, 100), reasons, design));
        }

        results.sort(Comparator.comparingInt(InteriorRecommendationResponse::getMatchScore).reversed());
        return results.stream().limit(5).toList();
    }

    private boolean matchesKeyword(String source, String preference) {
        if (source == null || preference == null || preference.isBlank()) {
            return false;
        }
        String[] tokens = preference.toLowerCase().split("[,\\s]+");
        String lowerSource = source.toLowerCase();
        for (String token : tokens) {
            if (token.length() > 2 && lowerSource.contains(token)) {
                return true;
            }
        }
        return false;
    }
}
