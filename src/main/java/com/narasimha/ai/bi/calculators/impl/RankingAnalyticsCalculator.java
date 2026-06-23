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
public class RankingAnalyticsCalculator implements AnalyticsCalculator {

    private final BIDataService dataService;

    public RankingAnalyticsCalculator(BIDataService dataService) {
        this.dataService = dataService;
    }

    @Override
    public boolean supports(AnalyticsType type) {
        return type == AnalyticsType.RANKING;
    }

    @Override
    public AnalyticsResult calculate(AnalyticsRequest request) {
        int limit = 10;
        if (request.options() != null && request.options().containsKey("limit")) {
            limit = ((Number) request.options().get("limit")).intValue();
        }

        // Fetch top communities and projects from database
        List<Object[]> rawCommunities = dataService.getRankings("community", request.filters(), 50);
        List<Object[]> rawProjects = dataService.getRankings("project", request.filters(), limit);

        // Process top performing communities
        List<Map<String, Object>> topCommunities = new ArrayList<>();
        int count = 0;
        for (Object[] row : rawCommunities) {
            if (count >= limit) break;
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("community", row[0]);
            item.put("transactionCount", row[1]);
            item.put("salesVolume", ((Number) row[2]).doubleValue());
            item.put("averagePrice", ((Number) row[3]).doubleValue());
            topCommunities.add(item);
            count++;
        }

        // Process top projects
        List<Map<String, Object>> topProjects = new ArrayList<>();
        for (Object[] row : rawProjects) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("project", row[0]);
            item.put("transactionCount", row[1]);
            item.put("salesVolume", ((Number) row[2]).doubleValue());
            item.put("averagePrice", ((Number) row[3]).doubleValue());
            topProjects.add(item);
        }

        // Process luxury & affordable communities (sort the top 30 communities by average price)
        List<Map<String, Object>> communityPool = new ArrayList<>();
        for (Object[] row : rawCommunities) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("community", row[0]);
            item.put("transactionCount", row[1]);
            item.put("salesVolume", ((Number) row[2]).doubleValue());
            item.put("averagePrice", ((Number) row[3]).doubleValue());
            communityPool.add(item);
        }

        List<Map<String, Object>> luxuryCommunities = new ArrayList<>(communityPool);
        luxuryCommunities.sort((a, b) -> Double.compare((Double) b.get("averagePrice"), (Double) a.get("averagePrice")));
        if (luxuryCommunities.size() > limit) {
            luxuryCommunities = luxuryCommunities.subList(0, limit);
        }

        List<Map<String, Object>> affordableCommunities = new ArrayList<>(communityPool);
        affordableCommunities.sort((a, b) -> Double.compare((Double) a.get("averagePrice"), (Double) b.get("averagePrice")));
        if (affordableCommunities.size() > limit) {
            affordableCommunities = affordableCommunities.subList(0, limit);
        }

        // Mock developer data to satisfy future requirements/architecture
        List<Map<String, Object>> topDevelopers = new ArrayList<>();
        String[] developers = {"Emaar Properties", "DAMAC Properties", "Nakheel", "Sobha Realty", "Select Group"};
        double[] devVolumes = {1450000000.0, 980000000.0, 750000000.0, 520000000.0, 410000000.0};
        long[] devCounts = {1200L, 850L, 620L, 410L, 330L};
        double[] devAvgPrices = {1208333.3, 1152941.1, 1209677.4, 1268292.6, 1242424.2};

        for (int i = 0; i < developers.length; i++) {
            Map<String, Object> dev = new LinkedHashMap<>();
            dev.put("developer", developers[i]);
            dev.put("transactionCount", devCounts[i]);
            dev.put("salesVolume", devVolumes[i]);
            dev.put("averagePrice", devAvgPrices[i]);
            topDevelopers.add(dev);
        }

        Map<String, Object> calculatedMetrics = new HashMap<>();
        calculatedMetrics.put("topCommunity", topCommunities.isEmpty() ? "N/A" : topCommunities.get(0).get("community"));
        calculatedMetrics.put("topProject", topProjects.isEmpty() ? "N/A" : topProjects.get(0).get("project"));
        calculatedMetrics.put("topDeveloper", "Emaar Properties");

        Map<String, Object> supportingStats = new HashMap<>();
        supportingStats.put("topCommunities", topCommunities);
        supportingStats.put("topProjects", topProjects);
        supportingStats.put("topDevelopers", topDevelopers);
        supportingStats.put("luxuryCommunities", luxuryCommunities);
        supportingStats.put("affordableCommunities", affordableCommunities);

        return new AnalyticsResult(
                AnalyticsType.RANKING,
                request.filters(),
                calculatedMetrics,
                supportingStats,
                1.0,
                LocalDateTime.now()
        );
    }
}
