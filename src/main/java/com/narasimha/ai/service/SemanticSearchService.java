package com.narasimha.ai.service;

import com.narasimha.ai.entity.TransactionEmbeddingEntity;
import java.util.List;

public interface SemanticSearchService {
    List<TransactionEmbeddingEntity> search(String question);
}
