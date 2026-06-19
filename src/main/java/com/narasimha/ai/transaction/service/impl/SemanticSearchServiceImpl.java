package com.narasimha.ai.transaction.service.impl;

import com.narasimha.ai.transaction.embedding.GeminiEmbeddingClient;
import com.narasimha.ai.transaction.entity.TransactionEmbeddingEntity;
import com.narasimha.ai.transaction.repository.TransactionEmbeddingRepository;
import com.narasimha.ai.transaction.service.SemanticSearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SemanticSearchServiceImpl implements SemanticSearchService {

    private static final Logger log = LoggerFactory.getLogger(SemanticSearchServiceImpl.class);

    private final GeminiEmbeddingClient embeddingClient;
    private final TransactionEmbeddingRepository embeddingRepository;

    public SemanticSearchServiceImpl(
            GeminiEmbeddingClient embeddingClient,
            TransactionEmbeddingRepository embeddingRepository) {
        this.embeddingClient = embeddingClient;
        this.embeddingRepository = embeddingRepository;
    }

    @Override
    public List<TransactionEmbeddingEntity> search(String question) {
        log.info("Initiating semantic search for: '{}'", question);
        long startTime = System.currentTimeMillis();

        // 1. Generate embedding from Gemini embedding client
        List<Double> doubleVector = embeddingClient.generateEmbedding(question).block();
        if (doubleVector == null || doubleVector.isEmpty()) {
            throw new RuntimeException("Failed to generate embedding for search query: " + question);
        }

        int dimension = doubleVector.size();
        log.info("Generated query embedding. Vector dimension: {}", dimension);

        // Convert List<Double> to float[]
        float[] floatVector = new float[dimension];
        for (int i = 0; i < dimension; i++) {
            floatVector[i] = doubleVector.get(i).floatValue();
        }

        // 2. Search Postgres using the native cosine similarity query
        List<TransactionEmbeddingEntity> results = embeddingRepository.findTop20SimilarEmbeddings(floatVector);
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        log.info("Top matches found: {}", results.size());
        log.info("Search execution time: {} ms", duration);

        return results;
    }
}
