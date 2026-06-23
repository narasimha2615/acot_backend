package com.domain.embedding.entity;

import com.domain.search.entity.KnowledgeDocument;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "knowledge_embeddings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KnowledgeEmbedding extends BaseEmbedding {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false)
    private KnowledgeDocument document;

    @Column(columnDefinition = "TEXT")
    private String metadata;
}
