package com.homebuild.backend.service.recommendation;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class RuleBasedInteriorVisualizationEngine implements InteriorVisualizationEngine {

    @Override
    public Map<String, Object> visualizeRoom(String roomType, String style, String wallColour, String flooringType, String notes) {
        String normalizedStyle = style != null ? style.toUpperCase() : "MODERN";
        Map<String, String> palette = switch (normalizedStyle) {
            case "MINIMAL", "MINIMALISTIC" -> Map.of("wall", "#ecebe7", "ceiling", "#fafafa", "floor", "#d8d3c8", "wood", "#c9b79c", "accent", "#1f1f1f");
            case "LUXURY" -> Map.of("wall", "#2c3a3a", "ceiling", "#ebe6da", "floor", "#a89f91", "wood", "#4a3426", "accent", "#c19a4b");
            case "BOHO" -> Map.of("wall", "#e3cdb4", "ceiling", "#f3ece1", "floor", "#c6a27a", "wood", "#9a6b43", "accent", "#b4533c");
            case "CLASSIC", "TRADITIONAL" -> Map.of("wall", "#cfd8d6", "ceiling", "#f6f4ef", "floor", "#8f8576", "wood", "#5c4332", "accent", "#8a2f3a");
            default -> Map.of("wall", "#d9d4cc", "ceiling", "#f4f2ee", "floor", "#b9a58c", "wood", "#8a6a4a", "accent", "#2f6f6a");
        };

        return Map.of(
                "mode", "RULE_BASED_FALLBACK",
                "aiReady", true,
                "roomType", roomType != null ? roomType : "Living room",
                "style", normalizedStyle,
                "palette", palette,
                "redesignSuggestions", List.of(
                        "Apply " + (wallColour != null && !wallColour.isBlank() ? wallColour : "coordinated neutral") + " matte finish on primary walls.",
                        "Pair with " + (flooringType != null && !flooringType.isBlank() ? flooringType : "vitrified tile") + " flooring and warm 3000K recessed lighting.",
                        "Keep focal furniture aligned with natural window light."
                ),
                "notesApplied", notes != null ? notes : ""
        );
    }
}
