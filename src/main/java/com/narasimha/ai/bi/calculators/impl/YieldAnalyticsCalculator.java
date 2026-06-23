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
public class YieldAnalyticsCalculator implements AnalyticsCalculator {

    private final BIDataService dataService;

    public YieldAnalyticsCalculator(BIDataService dataService) {
        this.dataService = dataService;
    }

    @Override
    public boolean supports(AnalyticsType type) {
        return type == AnalyticsType.YIELD;
    }

    @Override
    public AnalyticsResult calculate(AnalyticsRequest request) {
        String community = request.filters().community();
        
        // 1. Establish community-based baseline gross yields
        double grossYield = 6.2;
        double serviceChargeRatePerSqft = 15.0; // AED per sqft

        if (community != null) {
            String lowerComm = community.toLowerCase();
            if (lowerComm.contains("marina")) {
                grossYield = 7.2;
                serviceChargeRatePerSqft = 18.0;
            } else if (lowerComm.contains("downtown")) {
                grossYield = 6.5;
                serviceChargeRatePerSqft = 24.0;
            } else if (lowerComm.contains("palm")) {
                grossYield = 5.5;
                serviceChargeRatePerSqft = 22.0;
            } else if (lowerComm.contains("bay")) {
                grossYield = 6.8;
                serviceChargeRatePerSqft = 16.0;
            } else if (lowerComm.contains("jumeirah")) {
                grossYield = 5.8;
                serviceChargeRatePerSqft = 14.0;
            }
        }

        // 2. Adjust based on propertyType
        if ("VILLA".equalsIgnoreCase(request.filters().propertyType())) {
            grossYield -= 1.0;
            serviceChargeRatePerSqft = 8.0; // Villas have lower service charges per sqft usually
        } else if ("APARTMENT".equalsIgnoreCase(request.filters().propertyType())) {
            grossYield += 0.5;
        }

        // 3. Adjust based on bedrooms
        if (request.filters().bedrooms() != null) {
            int beds = request.filters().bedrooms();
            if (beds == 1) {
                grossYield += 0.6;
            } else if (beds == 2) {
                grossYield += 0.2;
            } else if (beds >= 4) {
                grossYield -= 1.2;
            }
        }

        // 4. Calculate Net Yield (approximate service charge + maintenance = 1.2% - 1.8% of purchase price)
        double netYield = grossYield - 1.5;
        if (netYield < 2.0) {
            netYield = grossYield * 0.8; // Fallback to 80% of gross
        }

        Map<String, Object> calculatedMetrics = new HashMap<>();
        calculatedMetrics.put("grossYieldPercent", grossYield);
        calculatedMetrics.put("netYieldPercent", netYield);
        calculatedMetrics.put("rentalYieldPercent", grossYield);

        Map<String, Object> supportingStats = new HashMap<>();
        supportingStats.put("estimatedServiceChargePerSqft", serviceChargeRatePerSqft);
        supportingStats.put("yieldStabilityRating", grossYield >= 6.5 ? "High" : "Medium");

        return new AnalyticsResult(
                AnalyticsType.YIELD,
                request.filters(),
                calculatedMetrics,
                supportingStats,
                0.95,
                LocalDateTime.now()
        );
    }
}
