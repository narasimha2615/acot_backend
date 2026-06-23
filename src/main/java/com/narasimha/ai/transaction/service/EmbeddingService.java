package com.narasimha.ai.transaction.service;

import com.narasimha.ai.analytics.dto.EmbeddingGenerationStats;
import com.narasimha.ai.transaction.entity.TransactionEntity;

import java.util.List;

public interface EmbeddingService {

    void generateEmbedding(
            TransactionEntity transaction);

    EmbeddingGenerationStats generateEmbeddings(
            List<TransactionEntity> transactions);

    void generateHistoricalEmbeddings();

    void generateMissingEmbeddings();
}