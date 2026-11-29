package com.homebuild.backend.controller;

import com.homebuild.backend.dto.ApiResponse;
import com.homebuild.backend.dto.BlueprintRecommendationResponse;
import com.homebuild.backend.dto.BlueprintRequestDto;
import com.homebuild.backend.entity.CustomFloorPlan;
import com.homebuild.backend.exception.ResourceNotFoundException;
import com.homebuild.backend.repository.CustomFloorPlanRepository;
import com.homebuild.backend.service.BlueprintService;
import com.homebuild.backend.service.recommendation.BudgetEstimationEngine;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/floor-plans")
public class FloorPlanController {

    private final CustomFloorPlanRepository floorPlanRepository;
    private final BlueprintService blueprintService;
    private final BudgetEstimationEngine budgetEstimationEngine;

    public FloorPlanController(CustomFloorPlanRepository floorPlanRepository,
                               BlueprintService blueprintService,
                               BudgetEstimationEngine budgetEstimationEngine) {
        this.floorPlanRepository = floorPlanRepository;
        this.blueprintService = blueprintService;
        this.budgetEstimationEngine = budgetEstimationEngine;
    }

    public record FloorPlanRequest(
            @NotBlank(message = "Plan name is required") String planName,
            Long userId,
            Long blueprintId,
            Double plotLengthFt,
            Double plotWidthFt,
            Double totalAreaSqFt,
            Integer floors,
            @NotBlank(message = "Floor plan JSON is required") String planJson,
            String roomMetadataJson
    ) {}

    @GetMapping
    public ResponseEntity<ApiResponse<List<CustomFloorPlan>>> listFloorPlans(
            @RequestParam(required = false) Long userId) {
        List<CustomFloorPlan> plans = userId != null
                ? floorPlanRepository.findByUserIdOrderByUpdatedAtDesc(userId)
                : floorPlanRepository.findAllByOrderByUpdatedAtDesc();
        return ResponseEntity.ok(ApiResponse.ok("Floor plans retrieved", plans));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomFloorPlan>> getFloorPlan(@PathVariable Long id) {
        CustomFloorPlan plan = floorPlanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CustomFloorPlan", id));
        return ResponseEntity.ok(ApiResponse.ok(plan));
    }

    @PostMapping
    @Transactional
    public ResponseEntity<ApiResponse<CustomFloorPlan>> createFloorPlan(@Valid @RequestBody FloorPlanRequest req) {
        CustomFloorPlan plan = new CustomFloorPlan();
        applyRequest(req, plan);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Floor plan saved", floorPlanRepository.save(plan)));
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<ApiResponse<CustomFloorPlan>> updateFloorPlan(
            @PathVariable Long id, @Valid @RequestBody FloorPlanRequest req) {
        CustomFloorPlan existing = floorPlanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CustomFloorPlan", id));
        applyRequest(req, existing);
        existing.setUpdatedAt(LocalDateTime.now());
        return ResponseEntity.ok(ApiResponse.ok("Floor plan updated", floorPlanRepository.save(existing)));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> deleteFloorPlan(@PathVariable Long id) {
        CustomFloorPlan existing = floorPlanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CustomFloorPlan", id));
        floorPlanRepository.delete(existing);
        return ResponseEntity.ok(ApiResponse.ok("Floor plan deleted", null));
    }

    @PostMapping("/match-blueprints")
    public ResponseEntity<ApiResponse<List<BlueprintRecommendationResponse>>> matchBlueprints(
            @Valid @RequestBody BlueprintRequestDto req) {
        return ResponseEntity.ok(ApiResponse.ok("Matching blueprints retrieved",
                blueprintService.recommendBlueprints(req)));
    }

    private void applyRequest(FloorPlanRequest req, CustomFloorPlan plan) {
        plan.setPlanName(req.planName().trim());
        plan.setUserId(req.userId());
        plan.setBlueprintId(req.blueprintId());
        double len = req.plotLengthFt() != null ? req.plotLengthFt() : 30.0;
        double wid = req.plotWidthFt() != null ? req.plotWidthFt() : 40.0;
        double area = req.totalAreaSqFt() != null ? req.totalAreaSqFt() : (len * wid);
        int floors = req.floors() != null && req.floors() > 0 ? req.floors() : 1;

        plan.setPlotLengthFt(len);
        plan.setPlotWidthFt(wid);
        plan.setTotalAreaSqFt(area);
        plan.setFloors(floors);
        plan.setPlanJson(req.planJson());
        plan.setRoomMetadataJson(req.roomMetadataJson());

        Map<String, Object> est = budgetEstimationEngine.estimateBudget(area * floors * 0.75, floors, "STANDARD", null);
        Object totalCost = est.get("estimatedTotalCostInr");
        if (totalCost instanceof BigDecimal bd) {
            plan.setEstimatedBudgetInr(bd);
        }
    }
}
