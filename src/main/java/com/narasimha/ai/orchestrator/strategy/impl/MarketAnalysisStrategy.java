package com.narasimha.ai.orchestrator.strategy.impl;

import com.narasimha.ai.transaction.dto.SearchFilters;
import com.narasimha.ai.orchestrator.model.Intent;
import com.narasimha.ai.orchestrator.model.IntentClassification;
import com.narasimha.ai.orchestrator.model.OrchestratorResponse;
import com.narasimha.ai.orchestrator.service.LLMService;
import com.narasimha.ai.orchestrator.strategy.ExecutionStrategy;
import com.narasimha.ai.bi.engine.BusinessIntelligenceEngine;
import com.narasimha.ai.bi.engine.AnalyticsRouter;
import com.narasimha.ai.bi.dto.AnalyticsRequest;
import com.narasimha.ai.bi.dto.AnalyticsResult;
import com.narasimha.ai.bi.enums.AnalyticsType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.*;

/**
 * Strategy implementation for MARKET_ANALYSIS and PRICE_TREND intents.
 */
@Component("orchestratorMarketAnalysisStrategy")
public class MarketAnalysisStrategy implements ExecutionStrategy {

    private static final Logger log = LoggerFactory.getLogger(MarketAnalysisStrategy.class);

    private final BusinessIntelligenceEngine biEngine;
    private final AnalyticsRouter analyticsRouter;
    private final LLMService llmService;

    public MarketAnalysisStrategy(BusinessIntelligenceEngine biEngine, AnalyticsRouter analyticsRouter, LLMService llmService) {
        this.biEngine = biEngine;
        this.analyticsRouter = analyticsRouter;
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
            Set<AnalyticsType> types = analyticsRouter.route(classification.intent(), query);
            AnalyticsRequest request = new AnalyticsRequest(types, filters, new HashMap<>());
            List<AnalyticsResult> results = biEngine.execute(request);

            Map<String, Object> stats = new HashMap<>();
            for (AnalyticsResult res : results) {
                if (res.type() == AnalyticsType.PRICE) {
                    stats.put("averageMarketPrice", res.calculatedMetrics().get("averagePrice"));
                    stats.put("medianMarketPrice", res.calculatedMetrics().get("medianPrice"));
                    stats.put("minPrice", res.calculatedMetrics().get("minPrice"));
                    stats.put("maxPrice", res.calculatedMetrics().get("maxPrice"));
                    stats.put("averagePricePerSqft", res.calculatedMetrics().get("averagePricePerSqft"));
                    stats.put("priceDistribution", res.supportingStats().get("priceDistribution"));
                    stats.put("transactionCount", res.supportingStats().get("transactionCount"));
                } else if (res.type() == AnalyticsType.GROWTH) {
                    stats.put("yearlyGrowth", res.supportingStats().get("yearlyGrowthSeries"));
                    stats.put("monthlyGrowth", res.supportingStats().get("monthlyGrowthSeries"));
                    stats.put("quarterlyGrowth", res.supportingStats().get("quarterlyGrowthSeries"));
                    stats.put("yearlyAppreciationPercent", res.calculatedMetrics().get("yearlyAppreciationPercent"));
                    stats.put("cagrPercent", res.calculatedMetrics().get("cagrPercent"));
                } else if (res.type() == AnalyticsType.DISTRIBUTION) {
                    stats.put("bedroomDistribution", res.supportingStats().get("bedroomDistribution"));
                    stats.put("propertyTypeDistribution", res.supportingStats().get("propertyTypeDistribution"));
                } else if (res.type() == AnalyticsType.TRANSACTION) {
                    stats.put("salesVolume", res.calculatedMetrics().get("salesVolume"));
                    stats.put("transactionCount", res.calculatedMetrics().get("transactionCount"));
                }
            }

            if (filters.community() != null && !filters.community().isBlank()) {
                Map<String, Object> commStats = new HashMap<>();
                commStats.put("community", filters.community());
                commStats.put("averagePrice", stats.get("averageMarketPrice"));
                commStats.put("transactionCount", stats.get("transactionCount"));
                stats.put("communityStats", commStats);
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

    @Override
    public Flux<OrchestratorResponse> executeStream(IntentClassification classification, String query) {
        log.info("Executing MarketAnalysisStrategy STREAM for intent: {}", classification.intent());
        SearchFilters filters = classification.filters();

        return Mono.fromCallable(() -> {
            Set<AnalyticsType> types = analyticsRouter.route(classification.intent(), query);
            AnalyticsRequest request = new AnalyticsRequest(types, filters, new HashMap<>());
            List<AnalyticsResult> results = biEngine.execute(request);

            Map<String, Object> stats = new HashMap<>();
            for (AnalyticsResult res : results) {
                if (res.type() == AnalyticsType.PRICE) {
                    stats.put("averageMarketPrice", res.calculatedMetrics().get("averagePrice"));
                    stats.put("medianMarketPrice", res.calculatedMetrics().get("medianPrice"));
                    stats.put("minPrice", res.calculatedMetrics().get("minPrice"));
                    stats.put("maxPrice", res.calculatedMetrics().get("maxPrice"));
                    stats.put("averagePricePerSqft", res.calculatedMetrics().get("averagePricePerSqft"));
                    stats.put("priceDistribution", res.supportingStats().get("priceDistribution"));
                    stats.put("transactionCount", res.supportingStats().get("transactionCount"));
                } else if (res.type() == AnalyticsType.GROWTH) {
                    stats.put("yearlyGrowth", res.supportingStats().get("yearlyGrowthSeries"));
                    stats.put("monthlyGrowth", res.supportingStats().get("monthlyGrowthSeries"));
                    stats.put("quarterlyGrowth", res.supportingStats().get("quarterlyGrowthSeries"));
                    stats.put("yearlyAppreciationPercent", res.calculatedMetrics().get("yearlyAppreciationPercent"));
                    stats.put("cagrPercent", res.calculatedMetrics().get("cagrPercent"));
                } else if (res.type() == AnalyticsType.DISTRIBUTION) {
                    stats.put("bedroomDistribution", res.supportingStats().get("bedroomDistribution"));
                    stats.put("propertyTypeDistribution", res.supportingStats().get("propertyTypeDistribution"));
                } else if (res.type() == AnalyticsType.TRANSACTION) {
                    stats.put("salesVolume", res.calculatedMetrics().get("salesVolume"));
                    stats.put("transactionCount", res.calculatedMetrics().get("transactionCount"));
                }
            }

            if (filters.community() != null && !filters.community().isBlank()) {
                Map<String, Object> commStats = new HashMap<>();
                commStats.put("community", filters.community());
                commStats.put("averagePrice", stats.get("averageMarketPrice"));
                commStats.put("transactionCount", stats.get("transactionCount"));
                stats.put("communityStats", commStats);
            }

            return stats;
        }).flatMapMany(stats -> {
            String prompt = buildPrompt(query, stats);
            List<String> highlights = new ArrayList<>();
            Double avgPrice = (Double) stats.get("averageMarketPrice");
            if (avgPrice != null) {
                highlights.add("Average Market Transaction Price: AED " + String.format("%,.2f", avgPrice));
            }
            if (stats.containsKey("communityStats")) {
                highlights.add("Analyzing community: " + filters.community());
            }

            OrchestratorResponse initialResponse = OrchestratorResponse.builder()
                    .intent(classification.intent() != null ? classification.intent().name() : null)
                    .answer("")
                    .data(stats)
                    .highlights(highlights)
                    .matchedFilters(filters)
                    .relatedQuestions(Arrays.asList(
                            "Which community in Dubai is growing the fastest?",
                            "Compare pricing between Downtown Dubai and Dubai Marina"
                    ))
                    .followUpSuggestions(Arrays.asList("Show me historical price trends in detail", "Request ROI investment advice"))
                    .build();

            Flux<OrchestratorResponse> stream = llmService.streamText(prompt)
                    .map(token -> OrchestratorResponse.builder()
                            .answer(token)
                            .build());

            return Flux.concat(Flux.just(initialResponse), stream);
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
