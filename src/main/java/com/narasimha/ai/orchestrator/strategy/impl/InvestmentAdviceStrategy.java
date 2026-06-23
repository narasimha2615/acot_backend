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
 * Strategy implementation for investment advice, ROI, rental index analysis, and property recommendations.
 */
@Component("orchestratorInvestmentAdviceStrategy")
public class InvestmentAdviceStrategy implements ExecutionStrategy {

    private static final Logger log = LoggerFactory.getLogger(InvestmentAdviceStrategy.class);

    private final BusinessIntelligenceEngine biEngine;
    private final AnalyticsRouter analyticsRouter;
    private final LLMService llmService;

    public InvestmentAdviceStrategy(BusinessIntelligenceEngine biEngine, AnalyticsRouter analyticsRouter, LLMService llmService) {
        this.biEngine = biEngine;
        this.analyticsRouter = analyticsRouter;
        this.llmService = llmService;
    }

    @Override
    public boolean supports(Intent intent) {
        return intent == Intent.INVESTMENT_ADVICE || intent == Intent.ROI_ANALYSIS
                || intent == Intent.RENTAL_ANALYSIS || intent == Intent.PROPERTY_RECOMMENDATION;
    }

    @Override
    public Mono<OrchestratorResponse> execute(IntentClassification classification, String query) {
        log.info("Executing InvestmentAdviceStrategy for intent: {}", classification.intent());
        SearchFilters filters = classification.filters();

        return Mono.fromCallable(() -> {
            Set<AnalyticsType> types = analyticsRouter.route(classification.intent(), query);
            AnalyticsRequest request = new AnalyticsRequest(types, filters, new HashMap<>());
            List<AnalyticsResult> results = biEngine.execute(request);

            Map<String, Object> data = new HashMap<>();
            for (AnalyticsResult res : results) {
                if (res.type() == AnalyticsType.ROI) {
                    data.put("roiPercent", res.calculatedMetrics().get("roiPercent"));
                    data.put("annualAppreciationEstimate", res.calculatedMetrics().get("annualAppreciationEstimate"));
                    data.put("rentalYieldEstimate", res.calculatedMetrics().get("rentalYieldEstimate"));
                    data.put("investmentRating", res.supportingStats().get("investmentRating"));
                } else if (res.type() == AnalyticsType.YIELD) {
                    data.put("grossYieldPercent", res.calculatedMetrics().get("grossYieldPercent"));
                    data.put("netYieldPercent", res.calculatedMetrics().get("netYieldPercent"));
                } else if (res.type() == AnalyticsType.GROWTH) {
                    data.put("yearlyGrowth", res.supportingStats().get("yearlyGrowthSeries"));
                } else if (res.type() == AnalyticsType.PRICE) {
                    data.put("marketAveragePrice", res.calculatedMetrics().get("averagePrice"));
                }
            }

            if (filters.community() != null && !filters.community().isBlank()) {
                Map<String, Object> commStats = new HashMap<>();
                commStats.put("community", filters.community());
                commStats.put("averagePrice", data.get("marketAveragePrice"));
                data.put("communityStats", commStats);
            }

            return data;
        }).flatMap(data -> {
            String prompt = buildPrompt(query, data);
            return llmService.generateText(prompt)
                    .map(answer -> {
                        List<String> highlights = new ArrayList<>();
                        highlights.add("Analyzing ROI and growth metrics");
                        if (filters.community() != null) {
                            highlights.add("Target Investment Area: " + filters.community());
                        }

                        return OrchestratorResponse.builder()
                                .answer(answer)
                                .data(data)
                                .highlights(highlights)
                                .matchedFilters(filters)
                                .relatedQuestions(Arrays.asList(
                                        "What is the average rental yield in Dubai Marina?",
                                        "Should I invest in off-plan or ready secondary properties?"
                                ))
                                .followUpSuggestions(Arrays.asList("Compare Downtown vs Dubai Marina ROI", "Show ready properties matching this budget"))
                                .build();
                    });
        });
    }

    @Override
    public Flux<OrchestratorResponse> executeStream(IntentClassification classification, String query) {
        log.info("Executing InvestmentAdviceStrategy STREAM for intent: {}", classification.intent());
        SearchFilters filters = classification.filters();

        return Mono.fromCallable(() -> {
            Set<AnalyticsType> types = analyticsRouter.route(classification.intent(), query);
            AnalyticsRequest request = new AnalyticsRequest(types, filters, new HashMap<>());
            List<AnalyticsResult> results = biEngine.execute(request);

            Map<String, Object> data = new HashMap<>();
            for (AnalyticsResult res : results) {
                if (res.type() == AnalyticsType.ROI) {
                    data.put("roiPercent", res.calculatedMetrics().get("roiPercent"));
                    data.put("annualAppreciationEstimate", res.calculatedMetrics().get("annualAppreciationEstimate"));
                    data.put("rentalYieldEstimate", res.calculatedMetrics().get("rentalYieldEstimate"));
                    data.put("investmentRating", res.supportingStats().get("investmentRating"));
                } else if (res.type() == AnalyticsType.YIELD) {
                    data.put("grossYieldPercent", res.calculatedMetrics().get("grossYieldPercent"));
                    data.put("netYieldPercent", res.calculatedMetrics().get("netYieldPercent"));
                } else if (res.type() == AnalyticsType.GROWTH) {
                    data.put("yearlyGrowth", res.supportingStats().get("yearlyGrowthSeries"));
                } else if (res.type() == AnalyticsType.PRICE) {
                    data.put("marketAveragePrice", res.calculatedMetrics().get("averagePrice"));
                }
            }

            if (filters.community() != null && !filters.community().isBlank()) {
                Map<String, Object> commStats = new HashMap<>();
                commStats.put("community", filters.community());
                commStats.put("averagePrice", data.get("marketAveragePrice"));
                data.put("communityStats", commStats);
            }

            return data;
        }).flatMapMany(data -> {
            String prompt = buildPrompt(query, data);
            List<String> highlights = new ArrayList<>();
            highlights.add("Analyzing ROI and growth metrics");
            if (filters.community() != null) {
                highlights.add("Target Investment Area: " + filters.community());
            }

            OrchestratorResponse initialResponse = OrchestratorResponse.builder()
                    .intent(classification.intent() != null ? classification.intent().name() : null)
                    .answer("")
                    .data(data)
                    .highlights(highlights)
                    .matchedFilters(filters)
                    .relatedQuestions(Arrays.asList(
                            "What is the average rental yield in Dubai Marina?",
                            "Should I invest in off-plan or ready secondary properties?"
                    ))
                    .followUpSuggestions(Arrays.asList("Compare Downtown vs Dubai Marina ROI", "Show ready properties matching this budget"))
                    .build();

            Flux<OrchestratorResponse> stream = llmService.streamText(prompt)
                    .map(token -> OrchestratorResponse.builder()
                            .answer(token)
                            .build());

            return Flux.concat(Flux.just(initialResponse), stream);
        });
    }

    private String buildPrompt(String query, Map<String, Object> data) {
        return """
                You are a senior real estate wealth advisor specializing in Dubai property investments.
                Generate a professional investment/ROI advisor analysis answering the user's query using the market stats below:

                User query: "%s"
                Market Stats:
                %s

                Include:
                - Market insights (ROI prospects, rental yield estimates, capital appreciation trends).
                - A risk-reward assessment of the target community or property type.
                - Actionable recommendations based on the user's criteria.
                - Never mention database, internal queries, SQL, schemas, or PGVector.
                """.formatted(query, data.toString());
    }
}
