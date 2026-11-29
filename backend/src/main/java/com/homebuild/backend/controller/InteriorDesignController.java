package com.homebuild.backend.controller;

import com.homebuild.backend.dto.*;
import com.homebuild.backend.entity.InteriorDesign;
import com.homebuild.backend.service.InteriorDesignService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interiors")
public class InteriorDesignController {

    private final InteriorDesignService interiorDesignService;

    public InteriorDesignController(InteriorDesignService interiorDesignService) {
        this.interiorDesignService = interiorDesignService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<InteriorDesign>>> getAllDesigns(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok("Interior designs retrieved",
                interiorDesignService.getAllDesigns(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InteriorDesign>> getDesignById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(interiorDesignService.getDesignById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<InteriorDesign>> createDesign(@Valid @RequestBody InteriorDesignDto dto) {
        InteriorDesign created = interiorDesignService.createDesign(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Interior design created successfully", created));
    }

    @PostMapping("/recommend")
    public ResponseEntity<ApiResponse<List<InteriorRecommendationResponse>>> recommendDesigns(
            @Valid @RequestBody InteriorRecommendationRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Interior design recommendations generated",
                interiorDesignService.recommendDesigns(request)));
    }
}
