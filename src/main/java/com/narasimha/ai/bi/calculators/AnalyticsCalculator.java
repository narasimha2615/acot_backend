package com.narasimha.ai.bi.calculators;

import com.narasimha.ai.bi.dto.AnalyticsRequest;
import com.narasimha.ai.bi.dto.AnalyticsResult;
import com.narasimha.ai.bi.enums.AnalyticsType;

/**
 * Common interface representing an analytics calculator strategy.
 */
public interface AnalyticsCalculator {
    /**
     * Determines whether the calculator supports the given analytics type.
     */
    boolean supports(AnalyticsType type);

    /**
     * Performs business calculation for the given analytics request context.
     */
    AnalyticsResult calculate(AnalyticsRequest request);
}
