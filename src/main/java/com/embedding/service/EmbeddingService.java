package com.embedding.service;

import com.domain.property.entity.Property;
import com.domain.search.entity.KnowledgeDocument;

public interface EmbeddingService {

    void generateMissingEmbeddings();

    void generatePropertyEmbedding(Property property);

    void generateKnowledgeEmbedding(KnowledgeDocument document);
}