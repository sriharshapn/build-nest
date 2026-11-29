package com.homebuild.backend.controller;

import com.homebuild.backend.dto.*;
import com.homebuild.backend.entity.Blueprint;
import com.homebuild.backend.entity.BlueprintRequest;
import com.homebuild.backend.service.BlueprintService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BlueprintController {

    private final BlueprintService blueprintService;

    public BlueprintController(BlueprintService blueprintService) {
        this.blueprintService = blueprintService;
    }

    @GetMapping("/blueprints")
    public ResponseEntity<ApiResponse<PagedResponse<Blueprint>>> getAllBlueprints(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok("Blueprints retrieved",
                blueprintService.getAllBlueprints(page, size)));
    }

    @GetMapping("/blueprints/{id}")
    public ResponseEntity<ApiResponse<Blueprint>> getBlueprintById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(blueprintService.getBlueprintById(id)));
    }

    @PostMapping("/blueprints")
    public ResponseEntity<ApiResponse<Blueprint>> createBlueprint(@Valid @RequestBody BlueprintDto dto) {
        Blueprint created = blueprintService.createBlueprint(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Blueprint created successfully", created));
    }

    @PostMapping("/blueprints/recommend")
    public ResponseEntity<ApiResponse<List<BlueprintRecommendationResponse>>> recommendBlueprints(
            @Valid @RequestBody BlueprintRequestDto request) {
        List<BlueprintRecommendationResponse> recommendations = blueprintService.recommendBlueprints(request);
        return ResponseEntity.ok(ApiResponse.ok("Blueprint recommendations generated", recommendations));
    }

    @PostMapping("/blueprint-requests")
    public ResponseEntity<ApiResponse<BlueprintRequest>> submitBlueprintRequest(
            @Valid @RequestBody BlueprintRequestDto request) {
        BlueprintRequest saved = blueprintService.saveBlueprintRequest(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Blueprint request saved successfully", saved));
    }

    @GetMapping("/blueprint-requests")
    public ResponseEntity<ApiResponse<List<BlueprintRequest>>> getAllBlueprintRequests() {
        return ResponseEntity.ok(ApiResponse.ok("Blueprint requests retrieved",
                blueprintService.getAllBlueprintRequests()));
    }
}
