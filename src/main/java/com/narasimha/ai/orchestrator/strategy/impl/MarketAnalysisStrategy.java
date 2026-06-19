package com.narasimha.ai.orchestrator.strategy.impl;

import com.narasimha.ai.transaction.dto.SearchFilters;
import com.narasimha.ai.orchestrator.model.Intent;
import com.narasimha.ai.orchestrator.model.IntentClassification;
import com.narasimha.ai.orchestrator.model.OrchestratorResponse;
import com.narasimha.ai.orchestrator.service.LLMService;
import com.narasimha.ai.orchestrator.strategy.ExecutionStrategy;
import com.narasimha.ai.analytics.service.AnalyticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.*;

/**
 * Strategy implementation for MARKET_ANALYSIS and PRICE_TREND intents.
 */
@Component("orchestratorMarketAnalysisStrategy")
public class MarketAnalysisStrategy implements ExecutionStrategy {

    private static final Logger log = LoggerFactory.getLogger(MarketAnalysisStrategy.class);

    private final AnalyticsService analyticsService;
    private final LLMService llmService;

    public MarketAnalysisStrategy(AnalyticsService analyticsService, LLMService llmService) {
        this.analyticsService = analyticsService;
        this.llmService = llmService;
    }

    @Override
    public boolean supports(Intent intent) {
        return intent == Intent.MARKET_ANALYSIS || intent == Intent.PRICE_TREND;
    }

    @Override
    public Mono<OrchestratorResponse> execute(IntentClassification classification, String query) {
        log.info("Executing MarketAnalysisStrategy for intent: {}", classification.intent());
        SearchFilters filters = classification.filters();

        return Mono.fromCallable(() -> {
            Map<String, Object> stats = new HashMap<>();

            // 1. General trends
            stats.put("averageMarketPrice", analyticsService.getAveragePrice());
            stats.put("marketTrend", analyticsService.getMarketTrend());
            stats.put("priceTrends", analyticsService.getPriceTrends());
            stats.put("yearlyGrowth", analyticsService.getYearlyGrowth());

            // 2. Community specific if defined
            if (filters.community() != null && !filters.community().isBlank()) {
                stats.put("communityStats", analyticsService.getCommunityStats(filters.community()));
            }

            return stats;
        }).flatMap(stats -> {
            String prompt = buildPrompt(query, stats);
            return llmService.generateText(prompt)
                    .map(answer -> {
                        List<String> highlights = new ArrayList<>();
                        Double avgPrice = (Double) stats.get("averageMarketPrice");
                        if (avgPrice != null) {
                            highlights.add("Average Market Transaction Price: AED " + String.format("%,.2f", avgPrice));
                        }
                        if (stats.containsKey("communityStats")) {
                            highlights.add("Analyzing community: " + filters.community());
                        }

                        return OrchestratorResponse.builder()
                                .answer(answer)
                                .data(stats)
                                .highlights(highlights)
                                .matchedFilters(filters)
                                .relatedQuestions(Arrays.asList(
                                        "Which community in Dubai is growing the fastest?",
                                        "Compare pricing between Downtown Dubai and Dubai Marina"
                                ))
                                .followUpSuggestions(Arrays.asList("Show me historical price trends in detail", "Request ROI investment advice"))
                                .build();
                    });
        });
    }

    private String buildPrompt(String query, Map<String, Object> stats) {
        return """
                You are a senior real estate market analyst specializing in Dubai Real Estate.
                Synthesize a professional, informative natural language answer summarizing Dubai's market metrics based on the query and database statistics below:

                User query: "%s"
                Market Stats:
                %s

                Guidelines:
                - Highlight key statistical figures (e.g. average prices, growth, or volume trends).
                - Present the trend in a structured, professional, yet easy-to-understand format.
                - Never mention database, internal queries, SQL, schemas, or PGVector.
                """.formatted(query, stats.toString());
    }
}
