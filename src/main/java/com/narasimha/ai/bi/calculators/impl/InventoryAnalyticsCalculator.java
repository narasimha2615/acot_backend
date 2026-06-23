package com.narasimha.ai.bi.calculators.impl;

import com.narasimha.ai.bi.calculators.AnalyticsCalculator;
import com.narasimha.ai.bi.dto.AnalyticsRequest;
import com.narasimha.ai.bi.dto.AnalyticsResult;
import com.narasimha.ai.bi.enums.AnalyticsType;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Component
public class InventoryAnalyticsCalculator implements AnalyticsCalculator {

    @Override
    public boolean supports(AnalyticsType type) {
        return type == AnalyticsType.INVENTORY;
    }

    @Override
    public AnalyticsResult calculate(AnalyticsRequest request) {
        String community = request.filters().community();
        
        // Mock data architecture matching typical community profiles
        long totalSupply = 12000;
        long totalDemandCount = 1800;
        long unsoldUnits = 450;
        long readyUnitsCount = 9500;
        long offPlanUnitsCount = 2500;

        if (community != null) {
            String lowerComm = community.toLowerCase();
            if (lowerComm.contains("marina")) {
                totalSupply = 25000;
                totalDemandCount = 3800;
                unsoldUnits = 310;
                readyUnitsCount = 23000;
                offPlanUnitsCount = 2000;
            } else if (lowerComm.contains("downtown")) {
                totalSupply = 18000;
                totalDemandCount = 2900;
                unsoldUnits = 240;
                readyUnitsCount = 15000;
                offPlanUnitsCount = 3000;
            } else if (lowerComm.contains("palm")) {
                totalSupply = 8000;
                totalDemandCount = 1500;
                unsoldUnits = 120;
                readyUnitsCount = 7000;
                offPlanUnitsCount = 1000;
            }
        }

        Map<String, Object> calculatedMetrics = new HashMap<>();
        calculatedMetrics.put("totalSupply", totalSupply);
        calculatedMetrics.put("totalDemand", totalDemandCount);
        calculatedMetrics.put("inventoryMonths", (double) unsoldUnits / (totalDemandCount / 12.0)); // months of supply
        calculatedMetrics.put("unsoldUnits", unsoldUnits);

        Map<String, Object> supportingStats = new HashMap<>();
        supportingStats.put("readyUnits", readyUnitsCount);
        supportingStats.put("offPlanUnits", offPlanUnitsCount);
        supportingStats.put("absorptionRatePercent", ((double) (totalDemandCount / 12.0) / totalPriceUnit(unsoldUnits)) * 100.0);
        supportingStats.put("marketState", unsoldUnits < 300 ? "Seller's Market" : (unsoldUnits > 600 ? "Buyer's Market" : "Balanced"));

        return new AnalyticsResult(
                AnalyticsType.INVENTORY,
                request.filters(),
                calculatedMetrics,
                supportingStats,
                0.80, // Lower confidence due to mock/extrapolated source
                LocalDateTime.now()
        );
    }

    private double totalPriceUnit(long unsold) {
        return unsold == 0 ? 1.0 : (double) unsold;
    }
}
