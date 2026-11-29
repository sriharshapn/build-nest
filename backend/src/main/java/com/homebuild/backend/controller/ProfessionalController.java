package com.homebuild.backend.controller;

import com.homebuild.backend.dto.*;
import com.homebuild.backend.service.ProfessionalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/professionals")
public class ProfessionalController {

    private final ProfessionalService professionalService;

    public ProfessionalController(ProfessionalService professionalService) {
        this.professionalService = professionalService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<ProfessionalResponse>>> getAllProfessionals(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok("Professionals retrieved",
                professionalService.getAllProfessionals(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProfessionalResponse>> getProfessionalById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(professionalService.getProfessionalById(id)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PagedResponse<ProfessionalResponse>>> searchProfessionals(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String specialization,
            @RequestParam(required = false) Integer minExperience,
            @RequestParam(required = false) String availability,
            @RequestParam(required = false) BigDecimal maxDailyRate,
            @RequestParam(required = false) BigDecimal maxProjectRate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok("Professional search results",
                professionalService.searchAndFilter(city, location, category, specialization,
                        minExperience, availability, maxDailyRate, maxProjectRate, page, size)));
    }

    @PostMapping("/recommend")
    public ResponseEntity<ApiResponse<List<ProfessionalRecommendationResponse>>> recommendProfessionals(
            @RequestBody ProfessionalRecommendationRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Recommended professionals",
                professionalService.recommendProfessionals(request)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProfessionalResponse>> createProfessional(
            @Valid @RequestBody ProfessionalRequest request) {
        ProfessionalResponse created = professionalService.createProfessional(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Professional profile created successfully", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProfessionalResponse>> updateProfessional(
            @PathVariable Long id,
            @Valid @RequestBody ProfessionalRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Professional profile updated",
                professionalService.updateProfessional(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProfessional(@PathVariable Long id) {
        professionalService.deleteProfessional(id);
        return ResponseEntity.ok(ApiResponse.ok("Professional profile deleted successfully", null));
    }
}
