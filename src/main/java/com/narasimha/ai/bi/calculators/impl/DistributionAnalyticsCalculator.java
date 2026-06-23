package com.narasimha.ai.bi.calculators.impl;

import com.narasimha.ai.bi.calculators.AnalyticsCalculator;
import com.narasimha.ai.bi.dto.AnalyticsRequest;
import com.narasimha.ai.bi.dto.AnalyticsResult;
import com.narasimha.ai.bi.enums.AnalyticsType;
import com.narasimha.ai.bi.services.BIDataService;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;

@Component
public class DistributionAnalyticsCalculator implements AnalyticsCalculator {

    private final BIDataService dataService;

    public DistributionAnalyticsCalculator(BIDataService dataService) {
        this.dataService = dataService;
    }

    @Override
    public boolean supports(AnalyticsType type) {
        return type == AnalyticsType.DISTRIBUTION;
    }

    @Override
    public AnalyticsResult calculate(AnalyticsRequest request) {
        // Fetch distributions from database
        List<Object[]> rawBeds = dataService.getRankings("bedrooms", request.filters(), 10);
        List<Object[]> rawTypes = dataService.getRankings("property_type", request.filters(), 10);
        List<Object[]> rawComms = dataService.getRankings("community", request.filters(), 10);
        Map<String, Long> priceDist = dataService.getPriceDistribution(request.filters());

        List<Map<String, Object>> bedroomDistribution = new ArrayList<>();
        for (Object[] row : rawBeds) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("bedrooms", row[0]);
            item.put("transactionCount", row[1]);
            item.put("salesVolume", ((Number) row[2]).doubleValue());
            item.put("averagePrice", ((Number) row[3]).doubleValue());
            bedroomDistribution.add(item);
        }

        List<Map<String, Object>> propertyTypeDistribution = new ArrayList<>();
        for (Object[] row : rawTypes) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("propertyType", row[0]);
            item.put("transactionCount", row[1]);
            item.put("salesVolume", ((Number) row[2]).doubleValue());
            item.put("averagePrice", ((Number) row[3]).doubleValue());
            propertyTypeDistribution.add(item);
        }

        List<Map<String, Object>> communityDistribution = new ArrayList<>();
        for (Object[] row : rawComms) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("community", row[0]);
            item.put("transactionCount", row[1]);
            item.put("salesVolume", ((Number) row[2]).doubleValue());
            item.put("averagePrice", ((Number) row[3]).doubleValue());
            communityDistribution.add(item);
        }

        // Mock developer distribution
        List<Map<String, Object>> developerDistribution = new ArrayList<>();
        String[] developers = {"Emaar Properties", "DAMAC Properties", "Nakheel", "Sobha Realty"};
        long[] counts = {450, 310, 240, 180};
        double[] volumes = {540000000.0, 350000000.0, 290000000.0, 220000000.0};
        for (int i = 0; i < developers.length; i++) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("developer", developers[i]);
            item.put("transactionCount", counts[i]);
            item.put("salesVolume", volumes[i]);
            item.put("averagePrice", volumes[i] / counts[i]);
            developerDistribution.add(item);
        }

        Map<String, Object> calculatedMetrics = new HashMap<>();
        calculatedMetrics.put("primaryPropertyType", propertyTypeDistribution.isEmpty() ? "N/A" : propertyTypeDistribution.get(0).get("propertyType"));
        calculatedMetrics.put("primaryBedrooms", bedroomDistribution.isEmpty() ? "N/A" : bedroomDistribution.get(0).get("bedrooms"));

        Map<String, Object> supportingStats = new HashMap<>();
        supportingStats.put("bedroomDistribution", bedroomDistribution);
        supportingStats.put("propertyTypeDistribution", propertyTypeDistribution);
        supportingStats.put("developerDistribution", developerDistribution);
        supportingStats.put("communityDistribution", communityDistribution);
        supportingStats.put("priceDistribution", priceDist);

        return new AnalyticsResult(
                AnalyticsType.DISTRIBUTION,
                request.filters(),
                calculatedMetrics,
                supportingStats,
                1.0,
                LocalDateTime.now()
        );
    }
}
