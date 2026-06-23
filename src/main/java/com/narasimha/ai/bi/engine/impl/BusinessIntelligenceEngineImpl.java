package com.narasimha.ai.bi.engine.impl;

import com.narasimha.ai.bi.calculators.AnalyticsCalculator;
import com.narasimha.ai.bi.dto.AnalyticsRequest;
import com.narasimha.ai.bi.dto.AnalyticsResult;
import com.narasimha.ai.bi.engine.BusinessIntelligenceEngine;
import com.narasimha.ai.bi.enums.AnalyticsType;
import com.narasimha.ai.bi.factory.CalculatorRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class BusinessIntelligenceEngineImpl implements BusinessIntelligenceEngine {

    private static final Logger log = LoggerFactory.getLogger(BusinessIntelligenceEngineImpl.class);
    private final CalculatorRegistry registry;

    public BusinessIntelligenceEngineImpl(CalculatorRegistry registry) {
        this.registry = registry;
    }

    @Override
    public List<AnalyticsResult> execute(AnalyticsRequest request) {
        log.info("Executing BI calculations for request types: {}", request.types());
        List<AnalyticsResult> results = new ArrayList<>();

        if (request.types() == null || request.types().isEmpty()) {
            log.warn("No AnalyticsType specified in request. Returning empty results.");
            return results;
        }

        for (AnalyticsType type : request.types()) {
            try {
                AnalyticsCalculator calculator = registry.getCalculator(type);
                log.debug("Routing type {} to calculator: {}", type, calculator.getClass().getSimpleName());
                AnalyticsResult result = calculator.calculate(request);
                results.add(result);
            } catch (Exception e) {
                log.error("Failed to execute calculator for type: {}. Error: {}", type, e.getMessage(), e);
            }
        }

        return results;
    }
}
