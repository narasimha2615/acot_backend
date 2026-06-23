package com.narasimha.ai.orchestrator.strategy.impl;

import com.narasimha.ai.transaction.dto.SearchFilters;
import com.narasimha.ai.orchestrator.model.Intent;
import com.narasimha.ai.orchestrator.model.IntentClassification;
import com.narasimha.ai.orchestrator.model.OrchestratorResponse;
import com.narasimha.ai.orchestrator.service.LLMService;
import com.narasimha.ai.orchestrator.strategy.ExecutionStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.*;

/**
 * Strategy implementation for general conversational queries.
 */
@Component("orchestratorGeneralChatStrategy")
public class GeneralChatStrategy implements ExecutionStrategy {

    private static final Logger log = LoggerFactory.getLogger(GeneralChatStrategy.class);

    private final LLMService llmService;

    public GeneralChatStrategy(LLMService llmService) {
        this.llmService = llmService;
    }

    @Override
    public boolean supports(Intent intent) {
        return intent == Intent.GENERAL_REAL_ESTATE_CHAT || intent == Intent.CUSTOMER_ASSISTANT
                || intent == Intent.UNKNOWN;
    }

    @Override
    public Mono<OrchestratorResponse> execute(IntentClassification classification, String query) {
        log.info("Executing GeneralChatStrategy for query: {}", query);
        SearchFilters filters = classification.filters();

        String prompt = buildPrompt(query);

        return llmService.generateText(prompt)
                .map(answer -> OrchestratorResponse.builder()
                        .answer(answer)
                        .data(Collections.emptyMap())
                        .highlights(Collections.singletonList("Conversational Chat Assistant"))
                        .matchedFilters(filters)
                        .relatedQuestions(Arrays.asList(
                                "How can I search for properties using STRATA?",
                                "Tell me about current average price trends in Dubai"
                        ))
                        .followUpSuggestions(Arrays.asList("Search properties", "Compare communities"))
                        .build());
    }

    @Override
    public Flux<OrchestratorResponse> executeStream(IntentClassification classification, String query) {
        log.info("Executing GeneralChatStrategy STREAM for query: {}", query);
        SearchFilters filters = classification.filters();

        String prompt = buildPrompt(query);

        OrchestratorResponse initialResponse = OrchestratorResponse.builder()
                .intent(classification.intent() != null ? classification.intent().name() : null)
                .answer("")
                .data(Collections.emptyMap())
                .highlights(Collections.singletonList("Conversational Chat Assistant"))
                .matchedFilters(filters)
                .relatedQuestions(Arrays.asList(
                        "How can I search for properties using STRATA?",
                        "Tell me about current average price trends in Dubai"
                ))
                .followUpSuggestions(Arrays.asList("Search properties", "Compare communities"))
                .build();

        Flux<OrchestratorResponse> stream = llmService.streamText(prompt)
                .map(token -> OrchestratorResponse.builder()
                        .answer(token)
                        .build());

        return Flux.concat(Flux.just(initialResponse), stream);
    }

    private String buildPrompt(String query) {
        return """
                You are STRATA's AI Virtual Assistant, a friendly and knowledgeable Dubai Real Estate expert.
                Answer the user's conversational query in a professional, polite, and helpful manner.

                User query: "%s"

                Include:
                - A direct, natural answer.
                - Guide the user on how STRATA can assist them with properties search, market aggregations, and RERA rules.
                - Never mention database, index, similarity, or internal configurations.
                """.formatted(query);
    }
}
