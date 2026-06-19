package com.narasimha.ai.transaction.service.impl;

import com.narasimha.ai.analytics.dto.EmbeddingGenerationStats;
import com.narasimha.ai.transaction.embedding.EmbeddingContentBuilder;
import com.narasimha.ai.transaction.embedding.GeminiEmbeddingClient;
import com.narasimha.ai.transaction.entity.TransactionEmbeddingEntity;
import com.narasimha.ai.transaction.entity.TransactionEntity;
import com.narasimha.ai.transaction.repository.TransactionEmbeddingRepository;
import com.narasimha.ai.transaction.repository.TransactionRepository;
import com.narasimha.ai.transaction.service.EmbeddingService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EmbeddingServiceImpl implements EmbeddingService {

    private final TransactionRepository transactionRepository;
    private final TransactionEmbeddingRepository embeddingRepository;
    private final GeminiEmbeddingClient embeddingClient;
    private final EmbeddingContentBuilder contentBuilder;

    public EmbeddingServiceImpl(
            TransactionRepository transactionRepository,
            TransactionEmbeddingRepository embeddingRepository,
            GeminiEmbeddingClient embeddingClient,
            EmbeddingContentBuilder contentBuilder) {

        this.transactionRepository = transactionRepository;
        this.embeddingRepository = embeddingRepository;
        this.embeddingClient = embeddingClient;
        this.contentBuilder = contentBuilder;
    }

    @Override
    public void generateEmbedding(TransactionEntity transaction) {

        if (embeddingRepository.existsByTransactionId(transaction.getTransactionId())) {
            return;
        }

        String content = contentBuilder.buildContent(transaction);

        List<Double> embedding = embeddingClient.generateEmbedding(content).block();
        if (embedding == null || embedding.isEmpty()) {
            throw new RuntimeException(
                    "Failed to generate embedding for transaction " + transaction.getTransactionId());
        }

        TransactionEmbeddingEntity entity = new TransactionEmbeddingEntity();

        entity.setTransactionId(transaction.getTransactionId());
        entity.setContent(content);

        // Convert List<Double> to float[] for pgvector column
        float[] floatArray = new float[embedding.size()];
        for (int i = 0; i < embedding.size(); i++) {
            floatArray[i] = embedding.get(i).floatValue();
        }
        entity.setEmbedding(floatArray);

        entity.setCreatedAt(LocalDateTime.now());

        embeddingRepository.save(entity);
    }

    @Override
    public EmbeddingGenerationStats generateEmbeddings(
            List<TransactionEntity> transactions) {

        System.out.println("Starting embedding generation...");

        int processed = transactions.size();
        int generated = 0;
        int skipped = 0;
        int failed = 0;

        for (TransactionEntity transaction : transactions) {
            try {
                if (embeddingRepository.existsByTransactionId(transaction.getTransactionId())) {
                    System.out.println("Skipping existing embedding for transaction " + transaction.getTransactionId());
                    skipped++;
                } else {
                    generateEmbedding(transaction);
                    System.out.println("Embedding generated for transaction " + transaction.getTransactionId());
                    generated++;
                }
            } catch (Exception e) {
                System.out.println("Embedding generation failed for transaction " + transaction.getTransactionId());
                failed++;
            }
        }

        EmbeddingGenerationStats stats = new EmbeddingGenerationStats(processed, generated, skipped, failed);
        System.out.println(stats);
        return stats;
    }

    @Override
    public void generateHistoricalEmbeddings() {

        List<TransactionEntity> transactions = transactionRepository.findAll();

        generateEmbeddings(transactions);

        System.out.println("Historical embedding generation completed.");
    }
}