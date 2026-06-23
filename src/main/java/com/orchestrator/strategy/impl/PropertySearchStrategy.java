package com.orchestrator.strategy.impl;

import com.search.dto.SearchFilters;
import com.embedding.client.GeminiEmbeddingClient;
import com.domain.embedding.entity.PropertyEmbedding;
import com.domain.embedding.repository.PropertyEmbeddingRepository;
import com.transaction.entity.TransactionEntity;
import com.orchestrator.model.Intent;
import com.orchestrator.model.IntentClassification;
import com.orchestrator.model.OrchestratorResponse;
import com.orchestrator.service.LLMService;
import com.orchestrator.strategy.ExecutionStrategy;
import com.transaction.repository.TransactionRepository;
import com.search.engine.FilterSpecification;
import com.search.engine.SemanticRanker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Execution strategy for PROPERTY_SEARCH and SIMILAR_PROPERTIES intents.
 */
@Component("orchestratorPropertySearchStrategy")
public class PropertySearchStrategy implements ExecutionStrategy {

    private static final Logger log = LoggerFactory.getLogger(PropertySearchStrategy.class);

    private final TransactionRepository transactionRepository;
    private final PropertyEmbeddingRepository propertyEmbeddingRepository;
    private final GeminiEmbeddingClient embeddingClient;
    private final LLMService llmService;
    private final SemanticRanker semanticRanker;

    public PropertySearchStrategy(
            TransactionRepository transactionRepository,
            PropertyEmbeddingRepository propertyEmbeddingRepository,
            GeminiEmbeddingClient embeddingClient,
            LLMService llmService,
            SemanticRanker semanticRanker) {
        this.transactionRepository = transactionRepository;
        this.propertyEmbeddingRepository = propertyEmbeddingRepository;
        this.embeddingClient = embeddingClient;
        this.llmService = llmService;
        this.semanticRanker = semanticRanker;
    }

    @Override
    public boolean supports(Intent intent) {
        return intent == Intent.PROPERTY_SEARCH || intent == Intent.SIMILAR_PROPERTIES;
    }

    @Override
    public Mono<OrchestratorResponse> execute(IntentClassification classification, String query) {
        log.info("Executing PropertySearchStrategy for intent: {}", classification.intent());
        SearchFilters filters = classification.filters();

        // 1. Fetch filtered transactions
        Specification<TransactionEntity> spec = FilterSpecification.fromFilters(filters);
        List<TransactionEntity> matchedTransactions = transactionRepository
                .findAll(spec, PageRequest.of(0, 100))
                .getContent();

        if (matchedTransactions.isEmpty()) {
            return Mono.just(OrchestratorResponse.builder()
                    .answer("No properties matching your criteria were found in our database.")
                    .matchedFilters(filters)
                    .highlights(Collections.singletonList("No database records match filters"))
                    .data(Collections.emptyList())
                    .build());
        }

        // 2. Generate embedding vector
        return embeddingClient.generateEmbedding(query)
                .flatMap(doubleVector -> {
                    float[] queryVector = new float[doubleVector.size()];
                    for (int i = 0; i < doubleVector.size(); i++) {
                        queryVector[i] = doubleVector.get(i).floatValue();
                    }

                    // Extract unique property IDs
                    List<UUID> propertyIds = matchedTransactions.stream()
                            .map(TransactionEntity::getProperty)
                            .filter(Objects::nonNull)
                            .map(com.domain.property.entity.Property::getId)
                            .distinct()
                            .collect(Collectors.toList());

                    // 3. Retrieve property vector similarity scores
                    List<PropertyEmbedding> similarities = propertyEmbeddingRepository
                            .findSimilaritiesForPropertyIds(propertyIds, queryVector);

                    // 4. Score and Rank properties using SemanticRanker
                    List<Map<String, Object>> scoredList = semanticRanker.rankResults(
                            matchedTransactions,
                            similarities,
                            filters,
                            query,
                            queryVector,
                            classification.intent().name()
                    );

                    // Take top 10 for LLM context synthesis
                    List<Map<String, Object>> topMatches = scoredList.subList(0, Math.min(scoredList.size(), 10));

                    // Retrieve metadata passed down from orchestrator context pipeline
                    String rewrittenQuery = "";
                    String conversationSummary = "";
                    if (classification.metadata() != null) {
                        rewrittenQuery = (String) classification.metadata().getOrDefault("rewrittenQuery", "");
                        conversationSummary = (String) classification.metadata().getOrDefault("conversationSummary", "");
                    }

                    // 5. Generate conversational summary using extended prompt builder
                    String prompt = buildPrompt(query, rewrittenQuery, conversationSummary, topMatches);
                    return llmService.generateText(prompt)
                            .map(answer -> {
                                List<String> highlights = new ArrayList<>();
                                if (!topMatches.isEmpty()) {
                                    Map<String, Object> best = topMatches.get(0);
                                    highlights.add("Top match in community: " + best.get("community") + " (" + best.get("project") + ")");
                                }
                                highlights.add("Matches found: " + scoredList.size());

                                return OrchestratorResponse.builder()
                                        .answer(answer)
                                        .data(scoredList)
                                        .highlights(highlights)
                                        .matchedFilters(filters)
                                        .relatedQuestions(Arrays.asList(
                                                "Show me properties in " + (filters.community() != null ? filters.community() : "Downtown") + " with ROI details",
                                                "What is the average price trend in this neighborhood?"
                                        ))
                                        .followUpSuggestions(Arrays.asList("Compare these top properties", "Request investment yield analysis"))
                                        .build();
                              });
                });
    }

    @Override
    public Flux<OrchestratorResponse> executeStream(IntentClassification classification, String query) {
        log.info("Executing PropertySearchStrategy STREAM for intent: {}", classification.intent());
        SearchFilters filters = classification.filters();

        // 1. Fetch filtered transactions
        Specification<TransactionEntity> spec = FilterSpecification.fromFilters(filters);
        List<TransactionEntity> matchedTransactions = transactionRepository
                .findAll(spec, PageRequest.of(0, 100))
                .getContent();

        if (matchedTransactions.isEmpty()) {
            return Flux.just(OrchestratorResponse.builder()
                    .intent(classification.intent() != null ? classification.intent().name() : null)
                    .answer("No properties matching your criteria were found in our database.")
                    .matchedFilters(filters)
                    .highlights(Collections.singletonList("No database records match filters"))
                    .data(Collections.emptyList())
                    .build());
        }

        // 2. Generate embedding vector
        return embeddingClient.generateEmbedding(query)
                .flatMapMany(doubleVector -> {
                    float[] queryVector = new float[doubleVector.size()];
                    for (int i = 0; i < doubleVector.size(); i++) {
                        queryVector[i] = doubleVector.get(i).floatValue();
                    }

                    // Extract unique property IDs
                    List<UUID> propertyIds = matchedTransactions.stream()
                            .map(TransactionEntity::getProperty)
                            .filter(Objects::nonNull)
                            .map(com.domain.property.entity.Property::getId)
                            .distinct()
                            .collect(Collectors.toList());

                    // 3. Retrieve property vector similarity scores
                    List<PropertyEmbedding> similarities = propertyEmbeddingRepository
                            .findSimilaritiesForPropertyIds(propertyIds, queryVector);

                    // 4. Score and Rank properties using SemanticRanker
                    List<Map<String, Object>> scoredList = semanticRanker.rankResults(
                            matchedTransactions,
                            similarities,
                            filters,
                            query,
                            queryVector,
                            classification.intent().name()
                    );

                    // Take top 10 for LLM context synthesis
                    List<Map<String, Object>> topMatches = scoredList.subList(0, Math.min(scoredList.size(), 10));

                    // Retrieve metadata passed down from orchestrator context pipeline
                    String rewrittenQuery = "";
                    String conversationSummary = "";
                    if (classification.metadata() != null) {
                        rewrittenQuery = (String) classification.metadata().getOrDefault("rewrittenQuery", "");
                        conversationSummary = (String) classification.metadata().getOrDefault("conversationSummary", "");
                    }

                    // 5. Generate conversational summary using extended prompt builder
                    String prompt = buildPrompt(query, rewrittenQuery, conversationSummary, topMatches);

                    List<String> highlights = new ArrayList<>();
                    if (!topMatches.isEmpty()) {
                        Map<String, Object> best = topMatches.get(0);
                        highlights.add("Top match in community: " + best.get("community") + " (" + best.get("project") + ")");
                    }
                    highlights.add("Matches found: " + scoredList.size());

                    OrchestratorResponse initialResponse = OrchestratorResponse.builder()
                            .intent(classification.intent() != null ? classification.intent().name() : null)
                            .answer("")
                            .data(scoredList)
                            .highlights(highlights)
                            .matchedFilters(filters)
                            .relatedQuestions(Arrays.asList(
                                    "Show me properties in " + (filters.community() != null ? filters.community() : "Downtown") + " with ROI details",
                                    "What is the average price trend in this neighborhood?"
                            ))
                            .followUpSuggestions(Arrays.asList("Compare these top properties", "Request investment yield analysis"))
                            .build();

                    Flux<OrchestratorResponse> stream = llmService.streamText(prompt)
                            .map(token -> OrchestratorResponse.builder()
                                    .answer(token)
                                    .build());

                    return Flux.concat(Flux.just(initialResponse), stream);
                });
    }

    private String buildPrompt(String query, String rewrittenQuery, String summary, List<Map<String, Object>> properties) {
        return """
                You are a professional real estate investment advisor specializing in Dubai Real Estate.
                Synthesize a helpful, conversational natural language summary for the user's query using the following context and list of matched properties:

                Conversation Summary Context:
                %s

                Rewritten search target query: "%s"
                User's query: "%s"

                Matched Properties (with relevance ranking and explanations):
                %s

                Include:
                - A summary overview of what is available.
                - Highlights of the top 2-3 properties (price, project, community).
                - A brief description of pricing.
                - Never mention technical terms (e.g. database, relevanceScore, vector, similarity, sql, pgvector, or internal system configurations).
                - Keep your tone professional and clean. Never expose internal reasoning or raw JSON arrays to the user.
                """.formatted(summary != null && !summary.isBlank() ? summary : "None", rewrittenQuery != null && !rewrittenQuery.isBlank() ? rewrittenQuery : query, query, properties.toString());
    }
}
