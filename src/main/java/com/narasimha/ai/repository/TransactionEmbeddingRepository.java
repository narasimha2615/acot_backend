package com.narasimha.ai.repository;

import com.narasimha.ai.entity.TransactionEmbeddingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionEmbeddingRepository
        extends JpaRepository<TransactionEmbeddingEntity, Long> {
}