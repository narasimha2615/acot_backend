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
 * Strategy implementation for investment advice, ROI, rental index analysis, and property recommendations.
 */
@Component("orchestratorInvestmentAdviceStrategy")
public class InvestmentAdviceStrategy implements ExecutionStrategy {

    private static final Logger log = LoggerFactory.getLogger(InvestmentAdviceStrategy.class);

    private final AnalyticsService analyticsService;
    private final LLMService llmService;

    public InvestmentAdviceStrategy(AnalyticsService analyticsService, LLMService llmService) {
        this.analyticsService = analyticsService;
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
            Map<String, Object> data = new HashMap<>();
            data.put("marketAveragePrice", analyticsService.getAveragePrice());
            data.put("marketTrend", analyticsService.getMarketTrend());
            data.put("yearlyGrowth", analyticsService.getYearlyGrowth());

            if (filters.community() != null && !filters.community().isBlank()) {
                data.put("communityStats", analyticsService.getCommunityStats(filters.community()));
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
