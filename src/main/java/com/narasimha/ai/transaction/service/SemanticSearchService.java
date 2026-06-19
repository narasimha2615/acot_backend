package com.narasimha.ai.transaction.service;

import com.narasimha.ai.transaction.entity.TransactionEmbeddingEntity;
import java.util.List;

public interface SemanticSearchService {
    List<TransactionEmbeddingEntity> search(String question);
}
