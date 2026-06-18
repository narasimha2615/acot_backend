package com.narasimha.ai.service;

import com.narasimha.ai.dto.EmbeddingGenerationStats;
import com.narasimha.ai.entity.TransactionEntity;

import java.util.List;

public interface EmbeddingService {

    void generateEmbedding(
            TransactionEntity transaction);

    EmbeddingGenerationStats generateEmbeddings(
            List<TransactionEntity> transactions);

    void generateHistoricalEmbeddings();
}