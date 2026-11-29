package com.homebuild.backend.service.recommendation;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class RuleBasedBudgetEstimationEngine implements BudgetEstimationEngine {

    @Override
    public Map<String, Object> estimateBudget(double builtUpAreaSqFt, int floors, String finishQuality, BigDecimal targetBudget) {
        String tier = finishQuality != null ? finishQuality.toUpperCase() : "STANDARD";
        double ratePerSqFt = switch (tier) {
            case "ECONOMY", "BASIC" -> 1650.0;
            case "LUXURY", "PREMIUM" -> 2650.0;
            default -> 2050.0;
        };

        BigDecimal totalEstimated = BigDecimal.valueOf(builtUpAreaSqFt * ratePerSqFt)
                .setScale(2, RoundingMode.HALF_UP);

        Map<String, BigDecimal> breakdown = new LinkedHashMap<>();
        breakdown.put("foundationAndStructure", totalEstimated.multiply(BigDecimal.valueOf(0.42)).setScale(0, RoundingMode.HALF_UP));
        breakdown.put("brickworkAndPlastering", totalEstimated.multiply(BigDecimal.valueOf(0.16)).setScale(0, RoundingMode.HALF_UP));
        breakdown.put("flooringAndTiles", totalEstimated.multiply(BigDecimal.valueOf(0.12)).setScale(0, RoundingMode.HALF_UP));
        breakdown.put("electricalAndPlumbing", totalEstimated.multiply(BigDecimal.valueOf(0.11)).setScale(0, RoundingMode.HALF_UP));
        breakdown.put("woodworkDoorsWindows", totalEstimated.multiply(BigDecimal.valueOf(0.10)).setScale(0, RoundingMode.HALF_UP));
        breakdown.put("paintingAndFinishing", totalEstimated.multiply(BigDecimal.valueOf(0.09)).setScale(0, RoundingMode.HALF_UP));

        boolean withinTarget = targetBudget == null || totalEstimated.compareTo(targetBudget) <= 0;

        return Map.of(
                "mode", "RULE_BASED_FALLBACK",
                "aiReady", true,
                "builtUpAreaSqFt", builtUpAreaSqFt,
                "floors", floors,
                "finishQuality", tier,
                "ratePerSqFtInr", ratePerSqFt,
                "estimatedTotalCostInr", totalEstimated,
                "withinTargetBudget", withinTarget,
                "costBreakdownInr", breakdown,
                "optimizationTips", List.of(
                        "Use AAC blocks instead of red clay bricks to reduce structural load and mortar cost by ~10%.",
                        "Standardize window and door sizes to minimize custom carpentry wastage.",
                        "Procure cement and TMT steel in bulk from local city suppliers."
                )
        );
    }
}
