package com.narasimha.ai.orchestrator.strategy.impl;

import com.narasimha.ai.dto.SearchFilters;
import com.narasimha.ai.embedding.GeminiEmbeddingClient;
import com.narasimha.ai.entity.TransactionEmbeddingEntity;
import com.narasimha.ai.entity.TransactionEntity;
import com.narasimha.ai.orchestrator.model.Intent;
import com.narasimha.ai.orchestrator.model.IntentClassification;
import com.narasimha.ai.orchestrator.model.OrchestratorResponse;
import com.narasimha.ai.orchestrator.service.LLMService;
import com.narasimha.ai.orchestrator.strategy.ExecutionStrategy;
import com.narasimha.ai.repository.TransactionEmbeddingRepository;
import com.narasimha.ai.repository.TransactionRepository;
import com.narasimha.ai.service.search.FilterSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Execution strategy for PROPERTY_SEARCH and SIMILAR_PROPERTIES intents.
 */
@Component("orchestratorPropertySearchStrategy")
public class PropertySearchStrategy implements ExecutionStrategy {

    private static final Logger log = LoggerFactory.getLogger(PropertySearchStrategy.class);

    private final TransactionRepository transactionRepository;
    private final TransactionEmbeddingRepository embeddingRepository;
    private final GeminiEmbeddingClient embeddingClient;
    private final LLMService llmService;

    public PropertySearchStrategy(
            TransactionRepository transactionRepository,
            TransactionEmbeddingRepository embeddingRepository,
            GeminiEmbeddingClient embeddingClient,
            LLMService llmService) {
        this.transactionRepository = transactionRepository;
        this.embeddingRepository = embeddingRepository;
        this.embeddingClient = embeddingClient;
        this.llmService = llmService;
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

        // Map to quickly resolve transaction by ID
        Map<String, TransactionEntity> transactionMap = matchedTransactions.stream()
                .collect(Collectors.toMap(TransactionEntity::getTransactionId, t -> t, (existing, replacement) -> existing));

        // 2. Generate embedding vector
        return embeddingClient.generateEmbedding(query)
                .flatMap(doubleVector -> {
                    float[] queryVector = new float[doubleVector.size()];
                    for (int i = 0; i < doubleVector.size(); i++) {
                        queryVector[i] = doubleVector.get(i).floatValue();
                    }

                    // 3. Retrieve vector similarity scores
                    List<String> transactionIds = new ArrayList<>(transactionMap.keySet());
                    List<TransactionEmbeddingEntity> similarities = embeddingRepository
                            .findSimilaritiesForTransactionIds(transactionIds, queryVector);

                    // 4. Score and Rank properties
                    List<Map<String, Object>> scoredList = new ArrayList<>();
                    for (TransactionEmbeddingEntity emb : similarities) {
                        TransactionEntity tx = transactionMap.get(emb.getTransactionId());
                        if (tx == null) continue;

                        double similarity = cosineSimilarity(queryVector, emb.getEmbedding());
                        double priceRelevance = calculatePriceRelevance(tx.getPrice(), filters);
                        double freshness = calculateFreshness(tx.getTransactionDate());

                        // Combined custom score
                        double finalScore = (0.6 * similarity) + (0.3 * priceRelevance) + (0.1 * freshness);

                        Map<String, Object> record = new HashMap<>();
                        record.put("transactionId", tx.getTransactionId());
                        record.put("community", tx.getCommunity());
                        record.put("project", tx.getProject());
                        record.put("propertyType", tx.getPropertyType());
                        record.put("bedrooms", tx.getBedrooms());
                        record.put("sizeSqft", tx.getSizeSqft());
                        record.put("price", tx.getPrice());
                        record.put("pricePerSqft", tx.getPricePerSqft());
                        record.put("transactionDate", tx.getTransactionDate().toString());
                        record.put("relevanceScore", finalScore);
                        scoredList.add(record);
                    }

                    // Sort descending
                    scoredList.sort((a, b) -> Double.compare((Double) b.get("relevanceScore"), (Double) a.get("relevanceScore")));

                    // Take top 10 for LLM context synthesis
                    List<Map<String, Object>> topMatches = scoredList.subList(0, Math.min(scoredList.size(), 10));

                    // 5. Generate conversational summary
                    String prompt = buildPrompt(query, topMatches);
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

    private double cosineSimilarity(float[] vectorA, float[] vectorB) {
        if (vectorA == null || vectorB == null || vectorA.length != vectorB.length) return 0.0;
        double dotProduct = 0.0, normA = 0.0, normB = 0.0;
        for (int i = 0; i < vectorA.length; i++) {
            dotProduct += vectorA[i] * vectorB[i];
            normA += Math.pow(vectorA[i], 2);
            normB += Math.pow(vectorB[i], 2);
        }
        return (normA == 0.0 || normB == 0.0) ? 0.0 : dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private double calculatePriceRelevance(BigDecimal price, SearchFilters filters) {
        if (price == null) return 0.5;
        double priceVal = price.doubleValue();
        if (filters.maxPrice() != null) {
            double maxPrice = filters.maxPrice();
            return priceVal <= maxPrice ? 1.0 - (priceVal / maxPrice) * 0.2 : 0.0;
        }
        if (filters.minPrice() != null) {
            double minPrice = filters.minPrice();
            return priceVal >= minPrice ? 1.0 : 0.0;
        }
        return 1.0;
    }

    private double calculateFreshness(LocalDate date) {
        if (date == null) return 0.5;
        long days = ChronoUnit.DAYS.between(date, LocalDate.now());
        return Math.exp(-days / 365.0);
    }

    private String buildPrompt(String query, List<Map<String, Object>> properties) {
        return """
                You are a professional real estate investment advisor specializing in Dubai Real Estate.
                Synthesize a helpful natural language summary for the user's query using the following list of matched properties:

                User's query: "%s"
                Matched Properties:
                %s

                Include:
                - A summary overview of what is available.
                - Highlights of the top 2-3 properties (price, project, community).
                - A brief description of pricing.
                - Never mention technical databases, similarity scores, SQL, pgvector, or internal system configurations.
                """.formatted(query, properties.toString());
    }
}
