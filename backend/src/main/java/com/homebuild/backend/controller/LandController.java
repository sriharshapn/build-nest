package com.homebuild.backend.controller;

import com.homebuild.backend.dto.ApiResponse;
import com.homebuild.backend.dto.LandRequest;
import com.homebuild.backend.dto.PagedResponse;
import com.homebuild.backend.entity.Land;
import com.homebuild.backend.service.LandService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/lands")
public class LandController {

    private final LandService landService;

    public LandController(LandService landService) {
        this.landService = landService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<Land>>> getAllAvailableLands(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy) {
        return ResponseEntity.ok(ApiResponse.ok("Available lands retrieved",
                landService.getAllAvailableLands(page, size, sortBy)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Land>> getLandById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(landService.getLandById(id)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Land>>> searchLands(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String location) {
        return ResponseEntity.ok(ApiResponse.ok("Land search results",
                landService.searchLands(city, location)));
    }

    @GetMapping("/filter")
    public ResponseEntity<ApiResponse<PagedResponse<Land>>> filterLands(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String landType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Double minArea,
            @RequestParam(required = false) Double maxArea,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok("Filtered lands retrieved",
                landService.filterLands(city, location, landType, status,
                        minPrice, maxPrice, minArea, maxArea, page, size)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Land>> createLand(@Valid @RequestBody LandRequest request) {
        Land created = landService.createLand(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Land listing created successfully", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Land>> updateLand(@PathVariable Long id,
                                                        @Valid @RequestBody LandRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Land listing updated",
                landService.updateLand(id, request)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Land>> updateLandStatus(@PathVariable Long id,
                                                              @RequestParam String status) {
        return ResponseEntity.ok(ApiResponse.ok("Land availability status updated",
                landService.updateAvailabilityStatus(id, status)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteLand(@PathVariable Long id) {
        landService.deleteLand(id);
        return ResponseEntity.ok(ApiResponse.ok("Land listing deleted successfully", null));
    }
}
