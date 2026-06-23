package com.bi.calculators;

import com.bi.dto.AnalyticsRequest;
import com.bi.dto.AnalyticsResult;
import com.bi.enums.AnalyticsType;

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
