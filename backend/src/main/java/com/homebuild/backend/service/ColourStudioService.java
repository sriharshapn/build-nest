package com.homebuild.backend.service;

import com.homebuild.backend.dto.InteriorRecommendationRequest;
import com.homebuild.backend.dto.InteriorRecommendationResponse;
import com.homebuild.backend.entity.CustomPalette;
import com.homebuild.backend.entity.InteriorColour;
import com.homebuild.backend.entity.InteriorDesign;
import com.homebuild.backend.exception.ResourceNotFoundException;
import com.homebuild.backend.repository.CustomPaletteRepository;
import com.homebuild.backend.repository.InteriorColourRepository;
import com.homebuild.backend.repository.InteriorDesignRepository;
import com.homebuild.backend.service.recommendation.InteriorRecommendationEngine;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ColourStudioService {

    public static final List<String> CATEGORIES = List.of(
            "Whites & Neutrals",
            "Beige & Cream",
            "Grey",
            "Browns & Wooden Tones",
            "Blues",
            "Greens",
            "Reds & Terracotta",
            "Yellows",
            "Pastels",
            "Dark & Luxury Shades"
    );

    private final InteriorColourRepository colourRepository;
    private final CustomPaletteRepository paletteRepository;
    private final InteriorDesignRepository interiorDesignRepository;
    private final InteriorRecommendationEngine interiorRecommendationEngine;

    public ColourStudioService(InteriorColourRepository colourRepository,
                               CustomPaletteRepository paletteRepository,
                               InteriorDesignRepository interiorDesignRepository,
                               InteriorRecommendationEngine interiorRecommendationEngine) {
        this.colourRepository = colourRepository;
        this.paletteRepository = paletteRepository;
        this.interiorDesignRepository = interiorDesignRepository;
        this.interiorRecommendationEngine = interiorRecommendationEngine;
    }

    public List<InteriorColour> getAllColours() {
        return colourRepository.findAll();
    }

    public List<InteriorColour> getColoursByCategory(String category) {
        return colourRepository.findByCategoryIgnoreCase(category);
    }

    public List<InteriorColour> searchColours(String query) {
        return colourRepository.findByColourNameContainingIgnoreCaseOrHexCodeContainingIgnoreCase(query, query);
    }

    public Map<String, Object> getHarmonies(String hexCode) {
        String cleanHex = normalizeHex(hexCode);
        Color base = Color.decode(cleanHex);
        float[] hsl = rgbToHsl(base.getRed(), base.getGreen(), base.getBlue());

        List<InteriorColour> allColours = colourRepository.findAll();

        List<String> complementaryHex = List.of(
                hslToHex((hsl[0] + 180f) % 360f, hsl[1], hsl[2])
        );
        List<String> monochromaticHex = List.of(
                hslToHex(hsl[0], hsl[1], Math.min(0.92f, hsl[2] + 0.22f)),
                hslToHex(hsl[0], hsl[1], Math.max(0.15f, hsl[2] - 0.18f)),
                hslToHex(hsl[0], Math.max(0.1f, hsl[1] - 0.2f), Math.min(0.85f, hsl[2] + 0.12f))
        );
        List<String> analogousHex = List.of(
                hslToHex((hsl[0] + 330f) % 360f, hsl[1], hsl[2]),
                hslToHex((hsl[0] + 30f) % 360f, hsl[1], hsl[2])
        );
        List<String> triadicHex = List.of(
                hslToHex((hsl[0] + 120f) % 360f, hsl[1], hsl[2]),
                hslToHex((hsl[0] + 240f) % 360f, hsl[1], hsl[2])
        );

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("baseHex", cleanHex);
        result.put("complementary", matchNearestColours(complementaryHex, allColours));
        result.put("monochromatic", matchNearestColours(monochromaticHex, allColours));
        result.put("analogous", matchNearestColours(analogousHex, allColours));
        result.put("triadic", matchNearestColours(triadicHex, allColours));
        return result;
    }

    public List<Map<String, Object>> recommendPalettes(String roomType, String style, BigDecimal budget) {
        List<InteriorDesign> designs = interiorDesignRepository.findAll();
        List<Map<String, Object>> recommendations = new ArrayList<>();

        for (InteriorDesign d : designs) {
            int score = 0;
            if (roomType != null && !roomType.isBlank()
                    && d.getRoomType().equalsIgnoreCase(roomType.trim().replace(" ", "_"))) {
                score += 40;
            }
            if (style != null && !style.isBlank()
                    && d.getInteriorStyle().equalsIgnoreCase(style.trim())) {
                score += 35;
            }
            if (budget != null && d.getMinBudget() != null && d.getMaxBudget() != null
                    && budget.compareTo(d.getMinBudget()) >= 0 && budget.compareTo(d.getMaxBudget()) <= 0) {
                score += 25;
            }

            if (score > 0 || (roomType == null && style == null)) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("designId", d.getId());
                item.put("paletteName", d.getDesignName() + " Palette");
                item.put("roomType", d.getRoomType());
                item.put("style", d.getInteriorStyle());
                item.put("budgetRange", d.getBudgetRangeLabel());
                item.put("matchScore", score);
                item.put("colours", Map.of(
                        "walls", d.getWallColorHex() != null ? d.getWallColorHex() : "#d9d4cc",
                        "ceiling", d.getCeilingColorHex() != null ? d.getCeilingColorHex() : "#f4f2ee",
                        "flooring", d.getFloorColorHex() != null ? d.getFloorColorHex() : "#b9a58c",
                        "doors", d.getWoodColorHex() != null ? d.getWoodColorHex() : "#8a6a4a",
                        "woodwork", d.getWoodColorHex() != null ? d.getWoodColorHex() : "#8a6a4a",
                        "furniture", d.getAccentColorHex() != null ? d.getAccentColorHex() : "#2f6f6a",
                        "accent", d.getAccentColorHex() != null ? d.getAccentColorHex() : "#2f6f6a"
                ));
                item.put("suggestions", Map.of(
                        "furniture", d.getFurnitureRecommendations(),
                        "woodwork", d.getWoodworkDesign(),
                        "flooring", d.getFlooringColour() + " " + d.getFlooringType().toLowerCase(),
                        "lighting", d.getLightingSuggestions(),
                        "decor", d.getDecorSuggestions()
                ));
                recommendations.add(item);
            }
        }

        recommendations.sort((a, b) -> Integer.compare((int) b.get("matchScore"), (int) a.get("matchScore")));
        return recommendations.stream().limit(6).toList();
    }

    public Map<String, Object> getDesignSuggestionsForPalette(String roomType, String style, BigDecimal budget,
                                                              String wallsHex, String flooringHex, String woodworkHex) {
        InteriorRecommendationRequest req = new InteriorRecommendationRequest();
        req.setRoomType(roomType != null && !roomType.isBlank() ? roomType.trim().toUpperCase().replace(" ", "_") : "LIVING_ROOM");
        req.setInteriorStyle(style != null && !style.isBlank() ? style.trim().toUpperCase() : "MODERN");
        req.setBudget(budget != null ? budget : new BigDecimal("200000"));
        req.setFlooringColour(inferColourCategoryName(flooringHex));
        req.setWallColourPreference(inferColourCategoryName(wallsHex));
        req.setWoodworkPreference(inferColourCategoryName(woodworkHex));

        List<InteriorRecommendationResponse> matches = interiorRecommendationEngine.recommend(
                req, interiorDesignRepository.findAll());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("paletteAnalysis", Map.of(
                "wallsTone", inferColourCategoryName(wallsHex),
                "flooringTone", inferColourCategoryName(flooringHex),
                "woodworkTone", inferColourCategoryName(woodworkHex)
        ));
        response.put("recommendedDesigns", matches);
        return response;
    }

    public List<CustomPalette> getSavedPalettes(Long userId) {
        if (userId != null) {
            return paletteRepository.findByUserIdOrderByUpdatedAtDesc(userId);
        }
        return paletteRepository.findAllByOrderByUpdatedAtDesc();
    }

    @Transactional
    public CustomPalette savePalette(CustomPalette palette) {
        palette.setId(null);
        palette.setCreatedAt(LocalDateTime.now());
        palette.setUpdatedAt(LocalDateTime.now());
        return paletteRepository.save(palette);
    }

    @Transactional
    public CustomPalette updatePalette(Long id, CustomPalette updated) {
        CustomPalette existing = paletteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CustomPalette", id));
        existing.setPaletteName(updated.getPaletteName());
        existing.setRoomType(updated.getRoomType());
        existing.setInteriorStyle(updated.getInteriorStyle());
        existing.setBudget(updated.getBudget());
        existing.setWallsHex(updated.getWallsHex());
        existing.setCeilingHex(updated.getCeilingHex());
        existing.setFlooringHex(updated.getFlooringHex());
        existing.setDoorsHex(updated.getDoorsHex());
        existing.setWoodworkHex(updated.getWoodworkHex());
        existing.setFurnitureHex(updated.getFurnitureHex());
        existing.setAccentHex(updated.getAccentHex());
        existing.setNotes(updated.getNotes());
        existing.setUpdatedAt(LocalDateTime.now());
        return paletteRepository.save(existing);
    }

    @Transactional
    public void deletePalette(Long id) {
        CustomPalette existing = paletteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CustomPalette", id));
        paletteRepository.delete(existing);
    }

    private String inferColourCategoryName(String hex) {
        if (hex == null || hex.isBlank()) return "White";
        String clean = normalizeHex(hex);
        Color target = Color.decode(clean);
        return colourRepository.findAll().stream()
                .min(Comparator.comparingDouble(c -> colorDistance(target, Color.decode(normalizeHex(c.getHexCode())))))
                .map(InteriorColour::getColourName)
                .orElse("Neutral");
    }

    private List<Map<String, Object>> matchNearestColours(List<String> hexList, List<InteriorColour> catalog) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (String hex : hexList) {
            Color target = Color.decode(hex);
            InteriorColour nearest = catalog.stream()
                    .min(Comparator.comparingDouble(c -> colorDistance(target, Color.decode(normalizeHex(c.getHexCode())))))
                    .orElse(null);
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("computedHex", hex);
            if (nearest != null) {
                entry.put("colour", nearest);
            }
            out.add(entry);
        }
        return out;
    }

    private double colorDistance(Color c1, Color c2) {
        int dr = c1.getRed() - c2.getRed();
        int dg = c1.getGreen() - c2.getGreen();
        int db = c1.getBlue() - c2.getBlue();
        return Math.sqrt(dr * dr + dg * dg + db * db);
    }

    private String normalizeHex(String hex) {
        if (hex == null || hex.isBlank()) return "#D9D4CC";
        String h = hex.trim();
        if (!h.startsWith("#")) h = "#" + h;
        return h.length() == 7 ? h.toUpperCase() : "#D9D4CC";
    }

    private float[] rgbToHsl(int r, int g, int b) {
        float rf = r / 255f, gf = g / 255f, bf = b / 255f;
        float max = Math.max(rf, Math.max(gf, bf));
        float min = Math.min(rf, Math.min(gf, bf));
        float h = 0, s, l = (max + min) / 2f;
        if (max != min) {
            float d = max - min;
            s = l > 0.5f ? d / (2f - max - min) : d / (max + min);
            if (max == rf) h = (gf - bf) / d + (gf < bf ? 6f : 0f);
            else if (max == gf) h = (bf - rf) / d + 2f;
            else h = (rf - gf) / d + 4f;
            h *= 60f;
        } else {
            s = 0;
        }
        return new float[]{h, s, l};
    }

    private String hslToHex(float h, float s, float l) {
        float c = (1f - Math.abs(2f * l - 1f)) * s;
        float x = c * (1f - Math.abs((h / 60f) % 2f - 1f));
        float m = l - c / 2f;
        float rf = 0, gf = 0, bf = 0;
        if (h < 60) { rf = c; gf = x; }
        else if (h < 120) { rf = x; gf = c; }
        else if (h < 180) { gf = c; bf = x; }
        else if (h < 240) { gf = x; bf = c; }
        else if (h < 300) { rf = x; bf = c; }
        else { rf = c; bf = x; }
        int r = Math.min(255, Math.max(0, Math.round((rf + m) * 255f)));
        int g = Math.min(255, Math.max(0, Math.round((gf + m) * 255f)));
        int b = Math.min(255, Math.max(0, Math.round((bf + m) * 255f)));
        return String.format("#%02X%02X%02X", r, g, b);
    }
}
