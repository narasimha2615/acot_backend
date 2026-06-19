package com.narasimha.ai.transaction.search.impl;

import com.narasimha.ai.transaction.dto.ParsedQuery;
import com.narasimha.ai.transaction.dto.SearchFilters;
import com.narasimha.ai.transaction.dto.SearchResultDto;
import com.narasimha.ai.transaction.repository.TransactionRepository;
import com.narasimha.ai.transaction.search.SearchStrategy;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.*;

/**
 * Strategy implementation for MARKET_INSIGHT and PRICE_TREND intents.
 */
@Component
public class MarketAnalysisStrategy implements SearchStrategy {

    private final TransactionRepository transactionRepository;

    public MarketAnalysisStrategy(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    public boolean supports(String intent) {
        return "MARKET_INSIGHT".equalsIgnoreCase(intent) || "PRICE_TREND".equalsIgnoreCase(intent);
    }

    @Override
    public Mono<SearchResultDto> execute(ParsedQuery parsedQuery) {
        return Mono.fromCallable(() -> {
            long startTime = System.currentTimeMillis();
            SearchFilters filters = parsedQuery.filters();
            Map<String, Object> stats = new HashMap<>();

            // 1. Fetch general market trend aggregations
            List<Object[]> marketTrendData = transactionRepository.getMarketTrend();
            if (marketTrendData != null && !marketTrendData.isEmpty()) {
                Object[] row = marketTrendData.get(0);
                stats.put("totalMarketTransactions", row[0]);
                stats.put("averageMarketPrice", row[1]);
                stats.put("averageMarketPricePerSqft", row[2]);
            }

            // 2. Fetch community specific statistics if requested
            if (filters.community() != null && !filters.community().isBlank()) {
                List<Object[]> communityStats = transactionRepository.getCommunityStats(filters.community());
                if (communityStats != null && !communityStats.isEmpty()) {
                    Object[] row = communityStats.get(0);
                    stats.put("communityName", row[0]);
                    stats.put("communityTransactionsCount", row[1]);
                    stats.put("communityAveragePrice", row[2]);
                }
            }

            // 3. Fetch price trends (yearly average price per sqft)
            List<Object[]> priceTrends = transactionRepository.getPriceTrends();
            if (priceTrends != null && !priceTrends.isEmpty()) {
                List<Map<String, Object>> trendList = new ArrayList<>();
                for (Object[] row : priceTrends) {
                    trendList.add(Map.of(
                            "year", row[0],
                            "averagePricePerSqft", row[1]
                    ));
                }
                stats.put("priceTrendsYearly", trendList);
            }

            // 4. Fetch yearly growth (yearly average transaction price)
            List<Object[]> yearlyGrowth = transactionRepository.getYearlyGrowth();
            if (yearlyGrowth != null && !yearlyGrowth.isEmpty()) {
                List<Map<String, Object>> growthList = new ArrayList<>();
                for (Object[] row : yearlyGrowth) {
                    growthList.add(Map.of(
                            "year", row[0],
                            "averagePrice", row[1]
                    ));
                }
                stats.put("yearlyGrowthAveragePrice", growthList);
            }

            // 5. Fetch top communities
            List<Object[]> topCommunities = transactionRepository.getTopCommunities();
            if (topCommunities != null && !topCommunities.isEmpty()) {
                List<Map<String, Object>> topCommList = new ArrayList<>();
                int limit = Math.min(topCommunities.size(), 5);
                for (int i = 0; i < limit; i++) {
                    Object[] row = topCommunities.get(i);
                    topCommList.add(Map.of(
                            "community", row[0],
                            "transactionCount", row[1]
                    ));
                }
                stats.put("topCommunities", topCommList);
            }

            stats.put("executionTimeMs", System.currentTimeMillis() - startTime);

            return new SearchResultDto(
                    null, // Answer generated later by AnswerGenerator
                    Collections.emptyList(), // No specific listings matching, since it's analytics
                    filters,
                    stats
            );
        });
    }
}
