package com.search.service;

import com.domain.embedding.entity.PropertyEmbedding;
import java.util.List;

public interface SemanticSearchService {
    List<PropertyEmbedding> search(String question);
}
