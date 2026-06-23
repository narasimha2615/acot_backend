package com.narasimha.ai.bi.calculators.impl;

import com.narasimha.ai.bi.calculators.AnalyticsCalculator;
import com.narasimha.ai.bi.dto.AnalyticsRequest;
import com.narasimha.ai.bi.dto.AnalyticsResult;
import com.narasimha.ai.bi.enums.AnalyticsType;
import com.narasimha.ai.bi.services.BIDataService;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Component
public class PriceAnalyticsCalculator implements AnalyticsCalculator {

    private final BIDataService dataService;

    public PriceAnalyticsCalculator(BIDataService dataService) {
        this.dataService = dataService;
    }

    @Override
    public boolean supports(AnalyticsType type) {
        return type == AnalyticsType.PRICE;
    }

    @Override
    public AnalyticsResult calculate(AnalyticsRequest request) {
        Map<String, Object> stats = dataService.getBasicPriceStats(request.filters());
        Map<String, Long> distribution = dataService.getPriceDistribution(request.filters());

        Map<String, Object> calculatedMetrics = new HashMap<>();
        calculatedMetrics.put("averagePrice", stats.get("averagePrice"));
        calculatedMetrics.put("medianPrice", stats.get("medianPrice"));
        calculatedMetrics.put("averagePricePerSqft", stats.get("averagePricePerSqft"));
        calculatedMetrics.put("medianPricePerSqft", stats.get("medianPricePerSqft"));
        calculatedMetrics.put("minPrice", stats.get("minPrice"));
        calculatedMetrics.put("maxPrice", stats.get("maxPrice"));

        Map<String, Object> supportingStats = new HashMap<>();
        supportingStats.put("transactionCount", stats.get("transactionCount"));
        supportingStats.put("priceDistribution", distribution);

        return new AnalyticsResult(
                AnalyticsType.PRICE,
                request.filters(),
                calculatedMetrics,
                supportingStats,
                1.0,
                LocalDateTime.now()
        );
    }
}
