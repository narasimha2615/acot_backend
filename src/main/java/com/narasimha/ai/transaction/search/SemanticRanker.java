package com.narasimha.ai.transaction.search;

import com.narasimha.ai.transaction.dto.SearchFilters;
import com.narasimha.ai.transaction.entity.TransactionEmbeddingEntity;
import com.narasimha.ai.transaction.entity.TransactionEntity;

import java.util.List;
import java.util.Map;

public interface SemanticRanker {
    List<Map<String, Object>> rankResults(
            List<TransactionEntity> transactions,
            List<TransactionEmbeddingEntity> similarities,
            SearchFilters filters,
            String query,
            float[] queryVector,
            String intent
    );
}
