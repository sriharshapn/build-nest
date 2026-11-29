package com.homebuild.backend.service.recommendation;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Abstraction for AI-based construction budget estimation and material optimization.
 * Currently uses standard Indian construction cost-per-sq.ft. rules; ready for ML/AI model integration.
 */
public interface BudgetEstimationEngine {
    Map<String, Object> estimateBudget(double builtUpAreaSqFt, int floors, String finishQuality, BigDecimal targetBudget);
}
