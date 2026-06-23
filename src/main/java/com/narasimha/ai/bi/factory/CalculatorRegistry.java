package com.narasimha.ai.bi.factory;

import com.narasimha.ai.bi.calculators.AnalyticsCalculator;
import com.narasimha.ai.bi.enums.AnalyticsType;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Registry containing all implementations of AnalyticsCalculator.
 */
@Component
public class CalculatorRegistry {

    private final Map<AnalyticsType, AnalyticsCalculator> registry = new HashMap<>();

    public CalculatorRegistry(List<AnalyticsCalculator> calculators) {
        for (AnalyticsCalculator calculator : calculators) {
            for (AnalyticsType type : AnalyticsType.values()) {
                if (calculator.supports(type)) {
                    registry.put(type, calculator);
                }
            }
        }
    }

    /**
     * Resolves the calculator implementing the business logic for the target analytics type.
     */
    public AnalyticsCalculator getCalculator(AnalyticsType type) {
        AnalyticsCalculator calculator = registry.get(type);
        if (calculator == null) {
            throw new IllegalArgumentException("No AnalyticsCalculator found matching type: " + type);
        }
        return calculator;
    }
}
