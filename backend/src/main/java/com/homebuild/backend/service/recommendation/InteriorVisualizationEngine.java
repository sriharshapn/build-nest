package com.homebuild.backend.service.recommendation;

import java.util.Map;

/**
 * Abstraction for AI-generated interior visualization and room redesign.
 * Currently backed by a rule-based fallback; can be connected to an image-generation AI API later.
 */
public interface InteriorVisualizationEngine {
    Map<String, Object> visualizeRoom(String roomType, String style, String wallColour, String flooringType, String notes);
}
