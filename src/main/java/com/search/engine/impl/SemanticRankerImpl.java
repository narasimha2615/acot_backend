package com.search.engine.impl;

import com.search.dto.SearchFilters;
import com.domain.embedding.entity.PropertyEmbedding;
import com.transaction.entity.TransactionEntity;
import com.search.engine.SemanticRanker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SemanticRankerImpl implements SemanticRanker {

    @Value("${search.ranking.weight.vector:0.45}")
    private double weightVector;

    @Value("${search.ranking.weight.filter:0.25}")
    private double weightFilter;

    @Value("${search.ranking.weight.intent:0.10}")
    private double weightIntent;

    @Value("${search.ranking.weight.recency:0.10}")
    private double weightRecency;

    @Value("${search.ranking.weight.business:0.10}")
    private double weightBusiness;

    @Value("${search.ranking.threshold.similarity:0.50}")
    private double similarityThreshold;

    @Override
    public List<Map<String, Object>> rankResults(
            List<TransactionEntity> transactions,
            List<PropertyEmbedding> similarities,
            SearchFilters filters,
            String query,
            float[] queryVector,
            String intent
    ) {
        if (transactions == null || transactions.isEmpty()) {
            return Collections.emptyList();
        }

        // Map similarities by property ID
        Map<UUID, PropertyEmbedding> similarityMap = similarities.stream()
                .filter(s -> s.getProperty() != null)
                .collect(Collectors.toMap(s -> s.getProperty().getId(), s -> s, (a, b) -> a));

        List<Map<String, Object>> ranked = new ArrayList<>();

        for (TransactionEntity tx : transactions) {
            PropertyEmbedding emb = null;
            if (tx.getProperty() != null) {
                emb = similarityMap.get(tx.getProperty().getId());
            }
            
            // 1. Vector Similarity
            double vectorSim = 0.5; // Default if no embedding exists
            if (emb != null) {
                vectorSim = cosineSimilarity(queryVector, emb.getEmbedding());
            }

            // 2. Filter Match
            double filterScore = calculateFilterMatch(tx, filters);

            // 3. Intent Match
            double intentScore = calculateIntentMatch(tx, intent);

            // 4. Recency
            double recencyScore = calculateRecency(tx.getTransactionDate());

            // 5. Business Rules
            double businessScore = calculateBusinessRules(tx, filters, vectorSim);

            // Composite Score
            double finalScore = (weightVector * vectorSim)
                    + (weightFilter * filterScore)
                    + (weightIntent * intentScore)
                    + (weightRecency * recencyScore)
                    + (weightBusiness * businessScore);

            // Explanation Tags
            List<String> explanations = generateExplanations(tx, filters, vectorSim, recencyScore);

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
            record.put("explanations", explanations);

            ranked.add(record);
        }

        // Sort descending
        ranked.sort((a, b) -> Double.compare((Double) b.get("relevanceScore"), (Double) a.get("relevanceScore")));
        return ranked;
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

    private double calculateFilterMatch(TransactionEntity tx, SearchFilters filters) {
        if (filters == null) return 1.0;

        int totalSpecified = 0;
        int matches = 0;

        if (filters.propertyType() != null) {
            totalSpecified++;
            if (filters.propertyType().equalsIgnoreCase(tx.getPropertyType())) matches++;
        }
        if (filters.bedrooms() != null) {
            totalSpecified++;
            if (filters.bedrooms().equals(tx.getBedrooms())) matches++;
        }
        if (filters.community() != null) {
            totalSpecified++;
            if (tx.getCommunity() != null && tx.getCommunity().toLowerCase().contains(filters.community().toLowerCase())) matches++;
        }
        if (filters.project() != null) {
            totalSpecified++;
            if (tx.getProject() != null && tx.getProject().toLowerCase().contains(filters.project().toLowerCase())) matches++;
        }
        if (filters.maxPrice() != null) {
            totalSpecified++;
            if (tx.getPrice() != null && tx.getPrice().doubleValue() <= filters.maxPrice()) matches++;
        }
        if (filters.minPrice() != null) {
            totalSpecified++;
            if (tx.getPrice() != null && tx.getPrice().doubleValue() >= filters.minPrice()) matches++;
        }

        return totalSpecified == 0 ? 1.0 : (double) matches / totalSpecified;
    }

    private double calculateIntentMatch(TransactionEntity tx, String intent) {
        return 1.0;
    }

    private double calculateRecency(LocalDate date) {
        if (date == null) return 0.5;
        long days = ChronoUnit.DAYS.between(date, LocalDate.now());
        return Math.exp(-days / 365.0);
    }

    private double calculateBusinessRules(TransactionEntity tx, SearchFilters filters, double similarity) {
        double score = 0.5; // base business rules score

        if (filters != null) {
            if (filters.community() != null && tx.getCommunity() != null && tx.getCommunity().equalsIgnoreCase(filters.community())) {
                score += 0.15;
            }
            if (filters.bedrooms() != null && filters.bedrooms().equals(tx.getBedrooms())) {
                score += 0.15;
            }
            if (filters.project() != null && tx.getProject() != null && tx.getProject().equalsIgnoreCase(filters.project())) {
                score += 0.15;
            }
        }

        // Penalize low similarity
        if (similarity < similarityThreshold) {
            score -= 0.20;
        }

        // Penalize missing critical parameters
        if (tx.getPrice() == null || tx.getSizeSqft() == null) {
            score -= 0.20;
        }

        return Math.max(0.0, Math.min(1.0, score));
    }

    private List<String> generateExplanations(TransactionEntity tx, SearchFilters filters, double similarity, double recency) {
        List<String> explanations = new ArrayList<>();

        if (filters != null) {
            if (filters.community() != null && tx.getCommunity() != null && tx.getCommunity().toLowerCase().contains(filters.community().toLowerCase())) {
                explanations.add("Matched Community");
            }
            if (filters.bedrooms() != null && filters.bedrooms().equals(tx.getBedrooms())) {
                explanations.add("Matched Bedrooms");
            }
            if (tx.getPrice() != null) {
                boolean priceMatch = true;
                if (filters.minPrice() != null && tx.getPrice().doubleValue() < filters.minPrice()) priceMatch = false;
                if (filters.maxPrice() != null && tx.getPrice().doubleValue() > filters.maxPrice()) priceMatch = false;
                if (priceMatch && (filters.minPrice() != null || filters.maxPrice() != null)) {
                    explanations.add("Price Range Match");
                }
            }
        }

        if (recency > 0.8) {
            explanations.add("Recent Transaction");
        }

        if (similarity > 0.75) {
            explanations.add("High Similarity");
        }

        return explanations;
    }
}
