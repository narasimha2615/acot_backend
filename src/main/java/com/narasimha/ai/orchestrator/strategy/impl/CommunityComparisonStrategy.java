package com.narasimha.ai.orchestrator.strategy.impl;

import com.narasimha.ai.transaction.dto.SearchFilters;
import com.narasimha.ai.orchestrator.model.Intent;
import com.narasimha.ai.orchestrator.model.IntentClassification;
import com.narasimha.ai.orchestrator.model.OrchestratorResponse;
import com.narasimha.ai.orchestrator.service.LLMService;
import com.narasimha.ai.orchestrator.strategy.ExecutionStrategy;
import com.narasimha.ai.bi.engine.BusinessIntelligenceEngine;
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
 * Strategy implementation for comparison intents: COMMUNITY_COMPARISON, PROPERTY_COMPARISON, etc.
 * Supports comparing communities, specific projects, and property types dynamically.
 */
@Component("orchestratorCommunityComparisonStrategy")
public class CommunityComparisonStrategy implements ExecutionStrategy {

    private static final Logger log = LoggerFactory.getLogger(CommunityComparisonStrategy.class);

    private final BusinessIntelligenceEngine biEngine;
    private final LLMService llmService;

    public CommunityComparisonStrategy(BusinessIntelligenceEngine biEngine, LLMService llmService) {
        this.biEngine = biEngine;
        this.llmService = llmService;
    }

    @Override
    public boolean supports(Intent intent) {
        return intent == Intent.COMMUNITY_COMPARISON || intent == Intent.PROPERTY_COMPARISON
                || intent == Intent.DEVELOPER_COMPARISON || intent == Intent.MARKET_COMPARISON;
    }

    @SuppressWarnings("unchecked")
    @Override
    public Mono<OrchestratorResponse> execute(IntentClassification classification, String query) {
        log.info("Executing CommunityComparisonStrategy for query: {}", query);
        SearchFilters filters = classification.filters();

        return Mono.fromCallable(() -> {
            // Read comparison parameters from classifier metadata
            String comparisonType = (String) classification.metadata().get("comparisonType");
            List<String> rawTargets = (List<String>) classification.metadata().get("comparisonTargets");
            
            if (comparisonType == null) {
                comparisonType = "COMMUNITY";
            }

            // Extract and normalize targets
            List<String> targets = extractComparisonTargets(rawTargets, query, filters, comparisonType);
            Map<String, Object> comparisonData = new HashMap<>();

            for (String target : targets) {
                // Construct target-specific filters
                SearchFilters targetFilters;
                if ("PROJECT".equalsIgnoreCase(comparisonType)) {
                    targetFilters = new SearchFilters(
                            filters.propertyType(), filters.bedrooms(), filters.bathrooms(),
                            filters.community(), target, filters.developer(),
                            filters.minPrice(), filters.maxPrice(), filters.minArea(), filters.maxArea(),
                            filters.completionStatus(), filters.furnishing(), filters.amenities(), filters.keywords()
                    );
                } else if ("PROPERTY_TYPE".equalsIgnoreCase(comparisonType)) {
                    targetFilters = new SearchFilters(
                            target, filters.bedrooms(), filters.bathrooms(),
                            filters.community(), filters.project(), filters.developer(),
                            filters.minPrice(), filters.maxPrice(), filters.minArea(), filters.maxArea(),
                            filters.completionStatus(), filters.furnishing(), filters.amenities(), filters.keywords()
                    );
                } else {
                    targetFilters = new SearchFilters(
                            filters.propertyType(), filters.bedrooms(), filters.bathrooms(),
                            target, filters.project(), filters.developer(),
                            filters.minPrice(), filters.maxPrice(), filters.minArea(), filters.maxArea(),
                            filters.completionStatus(), filters.furnishing(), filters.amenities(), filters.keywords()
                    );
                }

                // Query BI Engine
                AnalyticsRequest request = new AnalyticsRequest(Set.of(AnalyticsType.PRICE, AnalyticsType.TRANSACTION), targetFilters, new HashMap<>());
                List<AnalyticsResult> results = biEngine.execute(request);

                double avgPrice = 0.0;
                long count = 0;
                for (AnalyticsResult res : results) {
                    if (res.type() == AnalyticsType.PRICE) {
                        avgPrice = (Double) res.calculatedMetrics().get("averagePrice");
                        count = (Long) res.supportingStats().get("transactionCount");
                    }
                }

                if ("PROJECT".equalsIgnoreCase(comparisonType)) {
                    comparisonData.put(target, Map.of(
                            "project", target,
                            "transactionCount", count,
                            "averagePrice", avgPrice
                    ));
                } else if ("PROPERTY_TYPE".equalsIgnoreCase(comparisonType)) {
                    comparisonData.put(target, Map.of(
                            "propertyType", target,
                            "transactionCount", count,
                            "averagePrice", avgPrice
                    ));
                } else {
                    comparisonData.put(target, Map.of(
                            "community", target,
                            "transactionCount", count,
                            "averagePrice", avgPrice
                    ));
                }
            }

            comparisonData.put("comparisonType", comparisonType);
            return comparisonData;
        }).flatMap(comparisonData -> {
            String prompt = buildPrompt(query, comparisonData);
            return llmService.generateText(prompt)
                    .map(answer -> {
                        List<String> highlights = new ArrayList<>();
                        for (String key : comparisonData.keySet()) {
                            if (!key.equalsIgnoreCase("comparisonType")) {
                                highlights.add("Compared target stats: " + key);
                            }
                        }

                        return OrchestratorResponse.builder()
                                .answer(answer)
                                .data(comparisonData)
                                .highlights(highlights)
                                .matchedFilters(filters)
                                .relatedQuestions(Arrays.asList(
                                        "Which option offers better ROI or yields?",
                                        "Show me transactions in these categories"
                                ))
                                .followUpSuggestions(Arrays.asList("Request yield detail", "Perform investment analysis"))
                                .build();
                    });
        });
    }

    @SuppressWarnings("unchecked")
    @Override
    public Flux<OrchestratorResponse> executeStream(IntentClassification classification, String query) {
        log.info("Executing CommunityComparisonStrategy STREAM for query: {}", query);
        SearchFilters filters = classification.filters();

        return Mono.fromCallable(() -> {
            String comparisonType = (String) classification.metadata().get("comparisonType");
            List<String> rawTargets = (List<String>) classification.metadata().get("comparisonTargets");
            
            if (comparisonType == null) {
                comparisonType = "COMMUNITY";
            }

            List<String> targets = extractComparisonTargets(rawTargets, query, filters, comparisonType);
            Map<String, Object> comparisonData = new HashMap<>();

            for (String target : targets) {
                SearchFilters targetFilters;
                if ("PROJECT".equalsIgnoreCase(comparisonType)) {
                    targetFilters = new SearchFilters(
                            filters.propertyType(), filters.bedrooms(), filters.bathrooms(),
                            filters.community(), target, filters.developer(),
                            filters.minPrice(), filters.maxPrice(), filters.minArea(), filters.maxArea(),
                            filters.completionStatus(), filters.furnishing(), filters.amenities(), filters.keywords()
                    );
                } else if ("PROPERTY_TYPE".equalsIgnoreCase(comparisonType)) {
                    targetFilters = new SearchFilters(
                            target, filters.bedrooms(), filters.bathrooms(),
                            filters.community(), filters.project(), filters.developer(),
                            filters.minPrice(), filters.maxPrice(), filters.minArea(), filters.maxArea(),
                            filters.completionStatus(), filters.furnishing(), filters.amenities(), filters.keywords()
                    );
                } else {
                    targetFilters = new SearchFilters(
                            filters.propertyType(), filters.bedrooms(), filters.bathrooms(),
                            target, filters.project(), filters.developer(),
                            filters.minPrice(), filters.maxPrice(), filters.minArea(), filters.maxArea(),
                            filters.completionStatus(), filters.furnishing(), filters.amenities(), filters.keywords()
                    );
                }

                AnalyticsRequest request = new AnalyticsRequest(Set.of(AnalyticsType.PRICE, AnalyticsType.TRANSACTION), targetFilters, new HashMap<>());
                List<AnalyticsResult> results = biEngine.execute(request);

                double avgPrice = 0.0;
                long count = 0;
                for (AnalyticsResult res : results) {
                    if (res.type() == AnalyticsType.PRICE) {
                        avgPrice = (Double) res.calculatedMetrics().get("averagePrice");
                        count = (Long) res.supportingStats().get("transactionCount");
                    }
                }

                if ("PROJECT".equalsIgnoreCase(comparisonType)) {
                    comparisonData.put(target, Map.of(
                            "project", target,
                            "transactionCount", count,
                            "averagePrice", avgPrice
                    ));
                } else if ("PROPERTY_TYPE".equalsIgnoreCase(comparisonType)) {
                    comparisonData.put(target, Map.of(
                            "propertyType", target,
                            "transactionCount", count,
                            "averagePrice", avgPrice
                    ));
                } else {
                    comparisonData.put(target, Map.of(
                            "community", target,
                            "transactionCount", count,
                            "averagePrice", avgPrice
                    ));
                }
            }

            comparisonData.put("comparisonType", comparisonType);
            return comparisonData;
        }).flatMapMany(comparisonData -> {
            String prompt = buildPrompt(query, comparisonData);
            List<String> highlights = new ArrayList<>();
            for (String key : comparisonData.keySet()) {
                if (!key.equalsIgnoreCase("comparisonType")) {
                    highlights.add("Compared target stats: " + key);
                }
            }

            OrchestratorResponse initialResponse = OrchestratorResponse.builder()
                    .intent(classification.intent() != null ? classification.intent().name() : null)
                    .answer("")
                    .data(comparisonData)
                    .highlights(highlights)
                    .matchedFilters(filters)
                    .relatedQuestions(Arrays.asList(
                            "Which option offers better ROI or yields?",
                            "Show me transactions in these categories"
                    ))
                    .followUpSuggestions(Arrays.asList("Request yield detail", "Perform investment analysis"))
                    .build();

            Flux<OrchestratorResponse> stream = llmService.streamText(prompt)
                    .map(token -> OrchestratorResponse.builder()
                            .answer(token)
                            .build());

            return Flux.concat(Flux.just(initialResponse), stream);
        });
    }

    private List<String> extractComparisonTargets(List<String> rawTargets, String query, SearchFilters filters, String comparisonType) {
        List<String> targets = new ArrayList<>();

        if (rawTargets != null && !rawTargets.isEmpty()) {
            for (String t : rawTargets) {
                targets.add(normalizeTarget(t, comparisonType));
            }
        }

        // Fallback: search query content
        if (targets.size() < 2) {
            String lowerQuery = query.toLowerCase();
            if ("PROPERTY_TYPE".equalsIgnoreCase(comparisonType)) {
                if (lowerQuery.contains("apartment") || lowerQuery.contains("flat")) targets.add("Apartment");
                if (lowerQuery.contains("villa")) targets.add("Villa");
                if (lowerQuery.contains("townhouse")) targets.add("Townhouse");
            } else {
                if (lowerQuery.contains("downtown")) targets.add("Downtown Dubai");
                if (lowerQuery.contains("marina")) targets.add("Dubai Marina");
                if (lowerQuery.contains("bay")) targets.add("Business Bay");
                if (lowerQuery.contains("palm")) targets.add("Palm Jumeirah");
            }
        }

        // Defaults if none found
        if (targets.size() < 2) {
            if (targets.isEmpty()) {
                if ("PROPERTY_TYPE".equalsIgnoreCase(comparisonType)) {
                    targets.add("Apartment");
                    targets.add("Villa");
                } else {
                    targets.add("Downtown Dubai");
                    targets.add("Dubai Marina");
                }
            } else {
                String first = targets.get(0);
                if ("PROPERTY_TYPE".equalsIgnoreCase(comparisonType)) {
                    targets.add(first.equalsIgnoreCase("Apartment") ? "Villa" : "Apartment");
                } else {
                    targets.add(first.equalsIgnoreCase("Downtown Dubai") ? "Dubai Marina" : "Downtown Dubai");
                }
            }
        }

        return targets;
    }

    private String normalizeTarget(String t, String comparisonType) {
        String trimmed = t.trim();
        if ("COMMUNITY".equalsIgnoreCase(comparisonType)) {
            if (trimmed.equalsIgnoreCase("downtown")) return "Downtown Dubai";
            if (trimmed.equalsIgnoreCase("marina")) return "Dubai Marina";
            if (trimmed.equalsIgnoreCase("palm")) return "Palm Jumeirah";
        } else if ("PROPERTY_TYPE".equalsIgnoreCase(comparisonType)) {
            if (trimmed.equalsIgnoreCase("flat")) return "Apartment";
        }
        return trimmed;
    }

    private String buildPrompt(String query, Map<String, Object> comparisonData) {
        return """
                You are a senior real estate advisor specializing in comparative Dubai market research.
                Write a detailed comparison response matching the user's query using the database statistics below:

                User query: "%s"
                Comparison Data:
                %s

                Guidelines:
                - Highlight transaction counts, average prices, and qualitative differences.
                - Create a structured and well-formatted comparison overview.
                - Never mention technical schemas, backend service, database, or SQL queries.
                """.formatted(query, comparisonData.toString());
    }
}
