package com.narasimha.ai.bi.calculators.impl;

import com.narasimha.ai.bi.calculators.AnalyticsCalculator;
import com.narasimha.ai.bi.dto.AnalyticsRequest;
import com.narasimha.ai.bi.dto.AnalyticsResult;
import com.narasimha.ai.bi.enums.AnalyticsType;
import com.narasimha.ai.bi.services.BIDataService;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ROIAnalyticsCalculator implements AnalyticsCalculator {

    private final BIDataService dataService;

    public ROIAnalyticsCalculator(BIDataService dataService) {
        this.dataService = dataService;
    }

    @Override
    public boolean supports(AnalyticsType type) {
        return type == AnalyticsType.ROI;
    }

    @Override
    public AnalyticsResult calculate(AnalyticsRequest request) {
        String community = request.filters().community();
        
        // 1. Establish community-based baseline rental yields
        double baseYield = 6.2;
        double baseAppreciation = 5.0;

        if (community != null) {
            String lowerComm = community.toLowerCase();
            if (lowerComm.contains("marina")) {
                baseYield = 7.2;
                baseAppreciation = 8.5;
            } else if (lowerComm.contains("downtown")) {
                baseYield = 6.5;
                baseAppreciation = 9.0;
            } else if (lowerComm.contains("palm")) {
                baseYield = 5.5;
                baseAppreciation = 12.5;
            } else if (lowerComm.contains("bay")) {
                baseYield = 6.8;
                baseAppreciation = 7.0;
            } else if (lowerComm.contains("jumeirah")) {
                baseYield = 5.8;
                baseAppreciation = 10.0;
            }
        }

        // 2. Adjust based on propertyType
        if ("VILLA".equalsIgnoreCase(request.filters().propertyType())) {
            baseYield -= 1.0;
            baseAppreciation += 2.0; // Villas appreciate faster in current market
        } else if ("APARTMENT".equalsIgnoreCase(request.filters().propertyType())) {
            baseYield += 0.5;
        }

        // 3. Adjust based on bedrooms
        if (request.filters().bedrooms() != null) {
            int beds = request.filters().bedrooms();
            if (beds == 1) {
                baseYield += 0.6;
            } else if (beds == 2) {
                baseYield += 0.2;
            } else if (beds >= 4) {
                baseYield -= 1.2;
                baseAppreciation += 1.0;
            }
        }

        // 4. Incorporate real database appreciation if available
        List<Object[]> yearly = dataService.getYearlyStats(request.filters());
        if (yearly != null && yearly.size() >= 2) {
            double firstVal = ((Number) yearly.get(0)[1]).doubleValue();
            double lastVal = ((Number) yearly.get(yearly.size() - 1)[1]).doubleValue();
            int firstYear = ((Number) yearly.get(0)[0]).intValue();
            int lastYear = ((Number) yearly.get(yearly.size() - 1)[0]).intValue();
            int diff = lastYear - firstYear;
            if (diff > 0 && firstVal > 0) {
                double calculatedApprec = (Math.pow((lastVal / firstVal), 1.0 / diff) - 1.0) * 100.0;
                if (calculatedApprec > -20.0 && calculatedApprec < 40.0) {
                    baseAppreciation = calculatedApprec;
                }
            }
        }

        double roi = baseYield + baseAppreciation;

        Map<String, Object> calculatedMetrics = new HashMap<>();
        calculatedMetrics.put("roiPercent", roi);
        calculatedMetrics.put("annualAppreciationEstimate", baseAppreciation);
        calculatedMetrics.put("rentalYieldEstimate", baseYield);

        Map<String, Object> supportingStats = new HashMap<>();
        supportingStats.put("investmentRating", roi >= 14.0 ? "Strong Buy" : (roi >= 11.0 ? "Buy" : "Hold"));
        supportingStats.put("estimatedHoldPeriodYears", 5);

        return new AnalyticsResult(
                AnalyticsType.ROI,
                request.filters(),
                calculatedMetrics,
                supportingStats,
                0.90,
                LocalDateTime.now()
        );
    }
}
