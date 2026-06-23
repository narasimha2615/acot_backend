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
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.util.retry.Retry;

import java.time.Duration;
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

        List<Double> embedding = embeddingClient.generateEmbedding(content)
                .retryWhen(Retry.backoff(5, Duration.ofSeconds(2))
                        .filter(throwable -> {
                            if (throwable instanceof WebClientResponseException) {
                                int statusCode = ((WebClientResponseException) throwable).getStatusCode().value();
                                return statusCode == 429 || statusCode == 503 || statusCode >= 500;
                            }
                            return false;
                        })
                        .doBeforeRetry(retrySignal -> System.out
                                .println("Retrying embedding generation due to API rate limit/error (Attempt: "
                                        + (retrySignal.totalRetries() + 1) + "). Reason: "
                                        + retrySignal.failure().getMessage())))
                .block();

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

        System.out.println("Starting embedding generation for " + transactions.size() + " records...");

        int processed = transactions.size();
        int generated = 0;
        int skipped = 0;
        int failed = 0;

        for (TransactionEntity transaction : transactions) {
            try {
                if (embeddingRepository.existsByTransactionId(transaction.getTransactionId())) {
                    skipped++;
                } else {
                    generateEmbedding(transaction);
                    System.out.println("Embedding generated for transaction " + transaction.getTransactionId());
                    generated++;
                    // Delay execution to stay safely under Gemini free-tier limits and leave room
                    // for frontend chat queries (1 request / 8 seconds)
                    Thread.sleep(8000);
                }
            } catch (InterruptedException ie) {
                System.out.println("Embedding generation thread was interrupted.");
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                System.out.println("Embedding generation failed for transaction " + transaction.getTransactionId()
                        + ": " + e.getMessage());
                failed++;

                // If error is related to API rate limit or quota exhaustion, abort current
                // batch to prevent spamming
                String errorMsg = e.getMessage() != null ? e.getMessage().toLowerCase() : "";
                if (errorMsg.contains("429") || errorMsg.contains("quota") || errorMsg.contains("exhausted")
                        || errorMsg.contains("too many requests")) {
                    System.err.println(
                            "Gemini API Rate Limit or Quota Exceeded. Aborting the current batch to prevent API spam. Remaining records will be processed in subsequent sync runs.");
                    break;
                }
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

    @Override
    public void generateMissingEmbeddings() {
        System.out.println("Cleaning up orphaned embeddings...");
        try {
            int deleted = embeddingRepository.deleteOrphanedEmbeddings();
            if (deleted > 0) {
                System.out.println("Cleaned up " + deleted + " orphaned embeddings from the database.");
            }
        } catch (Exception e) {
            System.err.println("Failed to clean up orphaned embeddings: " + e.getMessage());
        }

        System.out.println("Scanning database for transactions lacking embeddings...");
        List<TransactionEntity> missing = transactionRepository.findTransactionsLackingEmbeddings();
        System.out.println("Found " + missing.size() + " transactions lacking embeddings.");
        if (!missing.isEmpty()) {
            generateEmbeddings(missing);
        }
    }
}