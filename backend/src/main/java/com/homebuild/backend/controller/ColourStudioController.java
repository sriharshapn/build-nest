package com.homebuild.backend.controller;

import com.homebuild.backend.dto.ApiResponse;
import com.homebuild.backend.entity.CustomPalette;
import com.homebuild.backend.entity.InteriorColour;
import com.homebuild.backend.exception.ResourceNotFoundException;
import com.homebuild.backend.repository.InteriorColourRepository;
import com.homebuild.backend.service.ColourStudioService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ColourStudioController {

    private final ColourStudioService colourStudioService;
    private final InteriorColourRepository colourRepository;

    public ColourStudioController(ColourStudioService colourStudioService,
                                  InteriorColourRepository colourRepository) {
        this.colourStudioService = colourStudioService;
        this.colourRepository = colourRepository;
    }

    public record PaletteRequest(
            @NotBlank(message = "Palette name is required") String paletteName,
            Long userId,
            String roomType,
            String interiorStyle,
            BigDecimal budget,
            @NotBlank(message = "Walls colour is required") String wallsHex,
            @NotBlank(message = "Ceiling colour is required") String ceilingHex,
            @NotBlank(message = "Flooring colour is required") String flooringHex,
            @NotBlank(message = "Doors colour is required") String doorsHex,
            @NotBlank(message = "Woodwork colour is required") String woodworkHex,
            @NotBlank(message = "Furniture colour is required") String furnitureHex,
            @NotBlank(message = "Accent colour is required") String accentHex,
            String notes
    ) {}

    @GetMapping("/colours")
    public ResponseEntity<ApiResponse<List<InteriorColour>>> getColours(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String q) {
        List<InteriorColour> list;
        if (q != null && !q.isBlank()) {
            list = colourStudioService.searchColours(q.trim());
        } else if (category != null && !category.isBlank()) {
            list = colourStudioService.getColoursByCategory(category.trim());
        } else {
            list = colourStudioService.getAllColours();
        }
        return ResponseEntity.ok(ApiResponse.ok("Colours retrieved", list));
    }

    @GetMapping("/colours/categories")
    public ResponseEntity<ApiResponse<List<String>>> getCategories() {
        return ResponseEntity.ok(ApiResponse.ok("Colour categories retrieved", ColourStudioService.CATEGORIES));
    }

    @GetMapping("/colours/harmonies")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getHarmoniesByHex(@RequestParam String hex) {
        return ResponseEntity.ok(ApiResponse.ok("Harmonies computed", colourStudioService.getHarmonies(hex)));
    }

    @GetMapping("/colours/{id}/harmonies")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getHarmoniesById(@PathVariable Long id) {
        InteriorColour colour = colourRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("InteriorColour", id));
        return ResponseEntity.ok(ApiResponse.ok("Harmonies computed", colourStudioService.getHarmonies(colour.getHexCode())));
    }

    @PostMapping("/colours/recommend-palette")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> recommendPalettes(
            @RequestBody Map<String, Object> body) {
        String roomType = body.get("roomType") != null ? body.get("roomType").toString() : null;
        String style = body.get("style") != null ? body.get("style").toString() : null;
        BigDecimal budget = body.get("budget") != null && !body.get("budget").toString().isBlank()
                ? new BigDecimal(body.get("budget").toString()) : null;
        return ResponseEntity.ok(ApiResponse.ok("Recommended palettes",
                colourStudioService.recommendPalettes(roomType, style, budget)));
    }

    @PostMapping("/colours/design-suggestions")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDesignSuggestions(
            @RequestBody Map<String, Object> body) {
        String roomType = body.get("roomType") != null ? body.get("roomType").toString() : "Living room";
        String style = body.get("style") != null ? body.get("style").toString() : "Modern";
        BigDecimal budget = body.get("budget") != null && !body.get("budget").toString().isBlank()
                ? new BigDecimal(body.get("budget").toString()) : new BigDecimal("200000");
        String wallsHex = body.get("wallsHex") != null ? body.get("wallsHex").toString() : "#D9D4CC";
        String flooringHex = body.get("flooringHex") != null ? body.get("flooringHex").toString() : "#B9A58C";
        String woodworkHex = body.get("woodworkHex") != null ? body.get("woodworkHex").toString() : "#8A6A4A";

        return ResponseEntity.ok(ApiResponse.ok("Complementary design suggestions",
                colourStudioService.getDesignSuggestionsForPalette(roomType, style, budget, wallsHex, flooringHex, woodworkHex)));
    }

    @GetMapping("/palettes")
    public ResponseEntity<ApiResponse<List<CustomPalette>>> getSavedPalettes(
            @RequestParam(required = false) Long userId) {
        return ResponseEntity.ok(ApiResponse.ok("Saved palettes retrieved",
                colourStudioService.getSavedPalettes(userId)));
    }

    @PostMapping("/palettes")
    public ResponseEntity<ApiResponse<CustomPalette>> savePalette(@Valid @RequestBody PaletteRequest req) {
        CustomPalette p = mapToEntity(req);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Palette saved", colourStudioService.savePalette(p)));
    }

    @PutMapping("/palettes/{id}")
    public ResponseEntity<ApiResponse<CustomPalette>> updatePalette(
            @PathVariable Long id, @Valid @RequestBody PaletteRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Palette updated",
                colourStudioService.updatePalette(id, mapToEntity(req))));
    }

    @DeleteMapping("/palettes/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePalette(@PathVariable Long id) {
        colourStudioService.deletePalette(id);
        return ResponseEntity.ok(ApiResponse.ok("Palette deleted", null));
    }

    private CustomPalette mapToEntity(PaletteRequest req) {
        CustomPalette p = new CustomPalette();
        p.setPaletteName(req.paletteName());
        p.setUserId(req.userId());
        p.setRoomType(req.roomType());
        p.setInteriorStyle(req.interiorStyle());
        p.setBudget(req.budget());
        p.setWallsHex(req.wallsHex());
        p.setCeilingHex(req.ceilingHex());
        p.setFlooringHex(req.flooringHex());
        p.setDoorsHex(req.doorsHex());
        p.setWoodworkHex(req.woodworkHex());
        p.setFurnitureHex(req.furnitureHex());
        p.setAccentHex(req.accentHex());
        p.setNotes(req.notes());
        return p;
    }
}
