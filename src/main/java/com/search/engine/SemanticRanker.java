package com.search.engine;

import com.search.dto.SearchFilters;
import com.domain.embedding.entity.PropertyEmbedding;
import com.transaction.entity.TransactionEntity;

import java.util.List;
import java.util.Map;

public interface SemanticRanker {
    List<Map<String, Object>> rankResults(
            List<TransactionEntity> transactions,
            List<PropertyEmbedding> similarities,
            SearchFilters filters,
            String query,
            float[] queryVector,
            String intent
    );
}
