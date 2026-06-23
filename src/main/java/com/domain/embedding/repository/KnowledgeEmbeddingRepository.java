package com.domain.embedding.repository;

import com.domain.embedding.entity.KnowledgeEmbedding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface KnowledgeEmbeddingRepository extends JpaRepository<KnowledgeEmbedding, UUID> {
    Optional<KnowledgeEmbedding> findByDocument_Id(UUID documentId);
}
