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
 * Strategy implementation for metadata information lookup (Developer, Project, Community, Off-plan, News, Portfolio).
 */
@Component("orchestratorInfoStrategy")
public class InfoStrategy implements ExecutionStrategy {

    private static final Logger log = LoggerFactory.getLogger(InfoStrategy.class);

    private final BusinessIntelligenceEngine biEngine;
    private final LLMService llmService;

    public InfoStrategy(BusinessIntelligenceEngine biEngine, LLMService llmService) {
        this.biEngine = biEngine;
        this.llmService = llmService;
    }

    @Override
    public boolean supports(Intent intent) {
        return intent == Intent.COMMUNITY_INFORMATION || intent == Intent.PROJECT_INFORMATION
                || intent == Intent.DEVELOPER_INFORMATION || intent == Intent.OFFPLAN_INFORMATION
                || intent == Intent.READY_PROPERTY_INFORMATION || intent == Intent.NEWS_SEARCH
                || intent == Intent.PORTFOLIO_ANALYSIS;
    }

    @Override
    public Mono<OrchestratorResponse> execute(IntentClassification classification, String query) {
        log.info("Executing InfoStrategy for intent: {}", classification.intent());
        SearchFilters filters = classification.filters();

        return Mono.fromCallable(() -> {
            Set<AnalyticsType> types = new HashSet<>();
            types.add(AnalyticsType.RANKING);
            if (filters.community() != null && !filters.community().isBlank()) {
                types.add(AnalyticsType.PRICE);
            }
            AnalyticsRequest request = new AnalyticsRequest(types, filters, new HashMap<>());
            List<AnalyticsResult> results = biEngine.execute(request);

            Map<String, Object> metaInfo = new HashMap<>();
            double avgPrice = 0.0;
            long count = 0;

            for (AnalyticsResult res : results) {
                if (res.type() == AnalyticsType.RANKING) {
                    metaInfo.put("topProjects", res.supportingStats().get("topProjects"));
                    metaInfo.put("topCommunities", res.supportingStats().get("topCommunities"));
                    metaInfo.put("topDevelopers", res.supportingStats().get("topDevelopers"));
                } else if (res.type() == AnalyticsType.PRICE) {
                    avgPrice = (Double) res.calculatedMetrics().get("averagePrice");
                    count = (Long) res.supportingStats().get("transactionCount");
                }
            }

            if (filters.community() != null && !filters.community().isBlank()) {
                Map<String, Object> commStats = new HashMap<>();
                commStats.put("community", filters.community());
                commStats.put("averagePrice", avgPrice);
                commStats.put("transactionCount", count);
                metaInfo.put("communityStats", commStats);
            }

            return metaInfo;
        }).flatMap(metaInfo -> {
            String prompt = buildPrompt(query, classification.intent().name(), metaInfo);
            return llmService.generateText(prompt)
                    .map(answer -> {
                        List<String> highlights = new ArrayList<>();
                        highlights.add("Target: " + classification.intent().name());
                        if (filters.community() != null) {
                            highlights.add("Community context: " + filters.community());
                        }

                        return OrchestratorResponse.builder()
                                .answer(answer)
                                .data(metaInfo)
                                .highlights(highlights)
                                .matchedFilters(filters)
                                .relatedQuestions(Arrays.asList(
                                        "Show me properties in " + (filters.community() != null ? filters.community() : "Downtown Dubai"),
                                        "Compare top developers in Dubai"
                                ))
                                .followUpSuggestions(Arrays.asList("Search off-plan properties", "Request investment assessment"))
                                .build();
                    });
        });
    }

    @Override
    public Flux<OrchestratorResponse> executeStream(IntentClassification classification, String query) {
        log.info("Executing InfoStrategy STREAM for intent: {}", classification.intent());
        SearchFilters filters = classification.filters();

        return Mono.fromCallable(() -> {
            Set<AnalyticsType> types = new HashSet<>();
            types.add(AnalyticsType.RANKING);
            if (filters.community() != null && !filters.community().isBlank()) {
                types.add(AnalyticsType.PRICE);
            }
            AnalyticsRequest request = new AnalyticsRequest(types, filters, new HashMap<>());
            List<AnalyticsResult> results = biEngine.execute(request);

            Map<String, Object> metaInfo = new HashMap<>();
            double avgPrice = 0.0;
            long count = 0;

            for (AnalyticsResult res : results) {
                if (res.type() == AnalyticsType.RANKING) {
                    metaInfo.put("topProjects", res.supportingStats().get("topProjects"));
                    metaInfo.put("topCommunities", res.supportingStats().get("topCommunities"));
                    metaInfo.put("topDevelopers", res.supportingStats().get("topDevelopers"));
                } else if (res.type() == AnalyticsType.PRICE) {
                    avgPrice = (Double) res.calculatedMetrics().get("averagePrice");
                    count = (Long) res.supportingStats().get("transactionCount");
                }
            }

            if (filters.community() != null && !filters.community().isBlank()) {
                Map<String, Object> commStats = new HashMap<>();
                commStats.put("community", filters.community());
                commStats.put("averagePrice", avgPrice);
                commStats.put("transactionCount", count);
                metaInfo.put("communityStats", commStats);
            }

            return metaInfo;
        }).flatMapMany(metaInfo -> {
            String prompt = buildPrompt(query, classification.intent().name(), metaInfo);
            List<String> highlights = new ArrayList<>();
            highlights.add("Target: " + classification.intent().name());
            if (filters.community() != null) {
                highlights.add("Community context: " + filters.community());
            }

            OrchestratorResponse initialResponse = OrchestratorResponse.builder()
                    .intent(classification.intent() != null ? classification.intent().name() : null)
                    .answer("")
                    .data(metaInfo)
                    .highlights(highlights)
                    .matchedFilters(filters)
                    .relatedQuestions(Arrays.asList(
                            "Show me properties in " + (filters.community() != null ? filters.community() : "Downtown Dubai"),
                            "Compare top developers in Dubai"
                    ))
                    .followUpSuggestions(Arrays.asList("Search off-plan properties", "Request investment assessment"))
                    .build();

            Flux<OrchestratorResponse> stream = llmService.streamText(prompt)
                    .map(token -> OrchestratorResponse.builder()
                            .answer(token)
                            .build());

            return Flux.concat(Flux.just(initialResponse), stream);
        });
    }

    private String buildPrompt(String query, String intentName, Map<String, Object> metaInfo) {
        return """
                You are a senior real estate advisor specializing in property lookups, developers, off-plan projects, and news in Dubai.
                Generate a professional info lookup response matching the user's query using the target intent and available statistics below:

                User query: "%s"
                Intent Name: %s
                Available Metadata:
                %s

                Guidelines:
                - Synthesize a comprehensive overview for developers, projects, off-plan properties, or community information.
                - Guide the user clearly.
                - Never mention technical database references, index keys, or SQL schemas.
                """.formatted(query, intentName, metaInfo.toString());
    }
}
