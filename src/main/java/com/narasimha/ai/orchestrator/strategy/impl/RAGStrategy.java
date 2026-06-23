package com.narasimha.ai.orchestrator.strategy.impl;

import com.narasimha.ai.transaction.dto.SearchFilters;
import com.narasimha.ai.orchestrator.model.Intent;
import com.narasimha.ai.orchestrator.model.IntentClassification;
import com.narasimha.ai.orchestrator.model.OrchestratorResponse;
import com.narasimha.ai.orchestrator.service.LLMService;
import com.narasimha.ai.orchestrator.service.MockRAGService;
import com.narasimha.ai.orchestrator.strategy.ExecutionStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.*;

/**
 * Strategy implementation for RAG and legal/regulatory questions (Ejari, Oqood, DLD, mortgage, FAQ).
 */
@Component("orchestratorRAGStrategy")
public class RAGStrategy implements ExecutionStrategy {

    private static final Logger log = LoggerFactory.getLogger(RAGStrategy.class);

    private final MockRAGService ragService;
    private final LLMService llmService;

    public RAGStrategy(MockRAGService ragService, LLMService llmService) {
        this.ragService = ragService;
        this.llmService = llmService;
    }

    @Override
    public boolean supports(Intent intent) {
        return intent == Intent.RAG_DOCUMENT_SEARCH || intent == Intent.LEGAL_INFORMATION
                || intent == Intent.EJARI_INFORMATION || intent == Intent.OQOOD_INFORMATION
                || intent == Intent.DLD_INFORMATION || intent == Intent.MORTGAGE_INFORMATION
                || intent == Intent.FAQ;
    }

    @Override
    public Mono<OrchestratorResponse> execute(IntentClassification classification, String query) {
        log.info("Executing RAGStrategy for intent: {}", classification.intent());
        SearchFilters filters = classification.filters();

        return Mono.fromCallable(() -> ragService.retrieveContext(query))
                .flatMap(chunks -> {
                    String prompt = buildPrompt(query, chunks);
                    return llmService.generateText(prompt)
                            .map(answer -> {
                                List<String> sources = new ArrayList<>();
                                sources.add("Official Dubai Land Department (DLD) Regulations Guide");
                                sources.add("RERA Real Estate Tenancy Framework Policies");

                                List<String> highlights = new ArrayList<>();
                                highlights.add("Synthesized from RERA regulations database");
                                highlights.add("Matches document chunks count: " + chunks.size());

                                return OrchestratorResponse.builder()
                                        .answer(answer)
                                        .data(chunks)
                                        .highlights(highlights)
                                        .sources(sources)
                                        .matchedFilters(filters)
                                        .relatedQuestions(Arrays.asList(
                                                "What are the fees to transfer property ownership in Dubai?",
                                                "How can I resolve a tenancy dispute in RERA?"
                                        ))
                                        .followUpSuggestions(Arrays.asList("Show me related legal fees", "Calculate mortgage rates"))
                                        .build();
                            });
                });
    }

    @Override
    public Flux<OrchestratorResponse> executeStream(IntentClassification classification, String query) {
        log.info("Executing RAGStrategy STREAM for intent: {}", classification.intent());
        SearchFilters filters = classification.filters();

        return Mono.fromCallable(() -> ragService.retrieveContext(query))
                .flatMapMany(chunks -> {
                    String prompt = buildPrompt(query, chunks);
                    List<String> sources = new ArrayList<>();
                    sources.add("Official Dubai Land Department (DLD) Regulations Guide");
                    sources.add("RERA Real Estate Tenancy Framework Policies");

                    List<String> highlights = new ArrayList<>();
                    highlights.add("Synthesized from RERA regulations database");
                    highlights.add("Matches document chunks count: " + chunks.size());

                    OrchestratorResponse initialResponse = OrchestratorResponse.builder()
                            .intent(classification.intent() != null ? classification.intent().name() : null)
                            .answer("")
                            .data(chunks)
                            .highlights(highlights)
                            .sources(sources)
                            .matchedFilters(filters)
                            .relatedQuestions(Arrays.asList(
                                    "What are the fees to transfer property ownership in Dubai?",
                                    "How can I resolve a tenancy dispute in RERA?"
                            ))
                            .followUpSuggestions(Arrays.asList("Show me related legal fees", "Calculate mortgage rates"))
                            .build();

                    Flux<OrchestratorResponse> stream = llmService.streamText(prompt)
                            .map(token -> OrchestratorResponse.builder()
                                    .answer(token)
                                    .build());

                    return Flux.concat(Flux.just(initialResponse), stream);
                });
    }

    private String buildPrompt(String query, List<String> chunks) {
        return """
                You are a senior compliance officer and legal consultant for Dubai Real Estate transactions.
                Your goal is to answer the user's question with authority, relying on the retrieved legal context chunks below:

                User's question: "%s"
                Retrieved Context:
                %s

                Guidelines:
                - Synthesize a concise, clear, and legally-correct response.
                - State rules and procedures accurately.
                - Never mention database, pgvector, similarity matching, or internal systems.
                - Cite general laws or regulatory guidelines where possible.
                """.formatted(query, chunks.toString());
    }
}
