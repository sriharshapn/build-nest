package com.homebuild.backend.controller;

import com.homebuild.backend.dto.ApiResponse;
import com.homebuild.backend.service.recommendation.BudgetEstimationEngine;
import com.homebuild.backend.service.recommendation.InteriorVisualizationEngine;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiFeaturesController {

    private final InteriorVisualizationEngine visualizationEngine;
    private final BudgetEstimationEngine budgetEstimationEngine;

    public AiFeaturesController(InteriorVisualizationEngine visualizationEngine,
                                BudgetEstimationEngine budgetEstimationEngine) {
        this.visualizationEngine = visualizationEngine;
        this.budgetEstimationEngine = budgetEstimationEngine;
    }

    public record VisualizeRoomRequest(
            @NotBlank(message = "Room type is required") String roomType,
            String style,
            String wallColour,
            String flooringType,
            String notes
    ) {}

    public record BudgetEstimateRequest(
            @Positive(message = "Built-up area must be positive") double builtUpAreaSqFt,
            @Min(value = 1, message = "Floors must be at least 1") int floors,
            String finishQuality,
            BigDecimal targetBudget
    ) {}

    @PostMapping("/visualize-room")
    public ResponseEntity<ApiResponse<Map<String, Object>>> visualizeRoom(@Valid @RequestBody VisualizeRoomRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Room visualization generated",
                visualizationEngine.visualizeRoom(req.roomType(), req.style(), req.wallColour(), req.flooringType(), req.notes())));
    }

    @PostMapping("/estimate-budget")
    public ResponseEntity<ApiResponse<Map<String, Object>>> estimateBudget(@Valid @RequestBody BudgetEstimateRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Budget estimation generated",
                budgetEstimationEngine.estimateBudget(req.builtUpAreaSqFt(), req.floors(), req.finishQuality(), req.targetBudget())));
    }
}
