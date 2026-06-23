package com.search.engine.impl;

import com.search.dto.ParsedQuery;
import com.search.dto.SearchResultDto;
import com.search.dto.SearchFilters;
import com.search.dto.PropertyMatchDto;
import com.embedding.client.GeminiEmbeddingClient;
import com.domain.embedding.entity.PropertyEmbedding;
import com.domain.embedding.repository.PropertyEmbeddingRepository;
import com.transaction.entity.TransactionEntity;
import com.transaction.repository.TransactionRepository;
import com.search.engine.FilterSpecification;
import com.search.engine.SearchStrategy;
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
 * Strategy implementation for PROPERTY_SEARCH intent.
 */
@Component
public class PropertySearchStrategy implements SearchStrategy {

    private final TransactionRepository transactionRepository;
    private final PropertyEmbeddingRepository propertyEmbeddingRepository;
    private final GeminiEmbeddingClient embeddingClient;

    public PropertySearchStrategy(
            TransactionRepository transactionRepository,
            PropertyEmbeddingRepository propertyEmbeddingRepository,
            GeminiEmbeddingClient embeddingClient) {
        this.transactionRepository = transactionRepository;
        this.propertyEmbeddingRepository = propertyEmbeddingRepository;
        this.embeddingClient = embeddingClient;
    }

    @Override
    public boolean supports(String intent) {
        return "PROPERTY_SEARCH".equalsIgnoreCase(intent);
    }

    @Override
    public Mono<SearchResultDto> execute(ParsedQuery parsedQuery) {
        long startTime = System.currentTimeMillis();
        SearchFilters filters = parsedQuery.filters();

        // 1. Build specification and fetch filtered transactions
        Specification<TransactionEntity> spec = FilterSpecification.fromFilters(filters);
        List<TransactionEntity> matchedTransactions = transactionRepository.findAll(spec, PageRequest.of(0, 100)).getContent();

        if (matchedTransactions.isEmpty()) {
            return Mono.just(new SearchResultDto(
                    "No properties matched your criteria.",
                    Collections.emptyList(),
                    filters,
                    Map.of("executionTimeMs", System.currentTimeMillis() - startTime, "totalResults", 0)
            ));
        }

        // 2. Generate embedding for query
        return embeddingClient.generateEmbedding(parsedQuery.semanticQuery())
                .map(doubleVector -> {
                    // Convert List<Double> to float[]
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

                    // 3. Perform pre-filtered vector similarity search on Property embeddings
                    List<PropertyEmbedding> similarities = propertyEmbeddingRepository
                            .findSimilaritiesForPropertyIds(propertyIds, queryVector);

                    // Group matched transactions by property ID
                    Map<UUID, List<TransactionEntity>> propertyTransactionsMap = matchedTransactions.stream()
                            .filter(t -> t.getProperty() != null)
                            .collect(Collectors.groupingBy(t -> t.getProperty().getId()));

                    // 4. Calculate similarity scores and apply weighted ranking scorer
                    List<PropertyMatchDto> results = new ArrayList<>();
                    for (PropertyEmbedding emb : similarities) {
                        List<TransactionEntity> txs = propertyTransactionsMap.get(emb.getProperty().getId());
                        if (txs == null || txs.isEmpty()) continue;
                        TransactionEntity tx = txs.get(0);

                        double similarity = cosineSimilarity(queryVector, emb.getEmbedding());
                        double priceRelevance = calculatePriceRelevance(tx.getPrice(), filters);
                        double freshness = calculateFreshness(tx.getTransactionDate());

                        // score = 0.6 * similarity + 0.3 * priceRelevance + 0.1 * freshness
                        double score = (0.6 * similarity) + (0.3 * priceRelevance) + (0.1 * freshness);

                        // Highlight matches
                        List<String> highlights = new ArrayList<>();
                        if (filters.community() != null && tx.getCommunity() != null &&
                                tx.getCommunity().toLowerCase().contains(filters.community().toLowerCase())) {
                            highlights.add("Located in desired community: " + tx.getCommunity());
                        }
                        if (filters.bedrooms() != null && Objects.equals(tx.getBedrooms(), filters.bedrooms())) {
                            highlights.add("Exact bedroom count: " + tx.getBedrooms());
                        }
                        if (similarity > 0.85) {
                            highlights.add("High semantic match context");
                        }

                        List<String> matchedFiltersList = new ArrayList<>();
                        if (filters.propertyType() != null) matchedFiltersList.add("propertyType");
                        if (filters.bedrooms() != null) matchedFiltersList.add("bedrooms");
                        if (filters.community() != null) matchedFiltersList.add("community");
                        if (filters.minPrice() != null || filters.maxPrice() != null) matchedFiltersList.add("price");

                        results.add(new PropertyMatchDto(
                                tx.getTransactionId(),
                                tx.getSource(),
                                tx.getCommunity(),
                                tx.getProject(),
                                tx.getPropertyType(),
                                tx.getBedrooms(),
                                tx.getSizeSqft(),
                                tx.getPrice(),
                                tx.getPricePerSqft(),
                                tx.getTransactionDate(),
                                score,
                                highlights,
                                matchedFiltersList
                        ));
                    }

                    // Sort by custom score descending
                    results.sort(Comparator.comparingDouble(PropertyMatchDto::score).reversed());

                    long duration = System.currentTimeMillis() - startTime;
                    Map<String, Object> stats = Map.of(
                            "executionTimeMs", duration,
                            "totalResults", results.size()
                    );

                    return new SearchResultDto(null, results, filters, stats);
                });
    }

    private double cosineSimilarity(float[] vectorA, float[] vectorB) {
        if (vectorA == null || vectorB == null || vectorA.length != vectorB.length) {
            return 0.0;
        }
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        for (int i = 0; i < vectorA.length; i++) {
            dotProduct += vectorA[i] * vectorB[i];
            normA += Math.pow(vectorA[i], 2);
            normB += Math.pow(vectorB[i], 2);
        }
        if (normA == 0.0 || normB == 0.0) {
            return 0.0;
        }
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private double calculatePriceRelevance(BigDecimal price, SearchFilters filters) {
        if (price == null) return 0.5;
        double priceVal = price.doubleValue();

        if (filters.maxPrice() != null) {
            double maxPrice = filters.maxPrice();
            if (priceVal <= maxPrice) {
                // Closer to maxPrice is fine, but cheaper is better!
                return 1.0 - (priceVal / maxPrice) * 0.2; // slight penalty for high price
            } else {
                return 0.0; // over budget is irrelevant
            }
        }

        if (filters.minPrice() != null) {
            double minPrice = filters.minPrice();
            return priceVal >= minPrice ? 1.0 : 0.0;
        }

        return 1.0; // No price filter
    }

    private double calculateFreshness(LocalDate date) {
        if (date == null) return 0.5;
        long days = ChronoUnit.DAYS.between(date, LocalDate.now());
        // Exponential decay: newer transactions have a score closer to 1.0
        return Math.exp(-days / 365.0);
    }
}
