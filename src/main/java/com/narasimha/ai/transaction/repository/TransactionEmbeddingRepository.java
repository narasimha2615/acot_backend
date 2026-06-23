package com.narasimha.ai.transaction.repository;

import com.narasimha.ai.transaction.entity.TransactionEmbeddingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionEmbeddingRepository
                extends JpaRepository<TransactionEmbeddingEntity, Long> {

        boolean existsByTransactionId(String transactionId);

        Optional<TransactionEmbeddingEntity> findByTransactionId(String transactionId);

        @Query(value = """
                SELECT * FROM transaction_embeddings
                ORDER BY embedding <=> CAST(:queryVector AS vector)
                LIMIT 20
                """, nativeQuery = true)
        List<TransactionEmbeddingEntity> findTop20SimilarEmbeddings(@Param("queryVector") float[] queryVector);

        @Query(value = """
                SELECT * FROM transaction_embeddings
                WHERE transaction_id IN (:transactionIds)
                ORDER BY embedding <=> CAST(:queryVector AS vector)
                LIMIT 20
                """, nativeQuery = true)
        List<TransactionEmbeddingEntity> findSimilaritiesForTransactionIds(
                @Param("transactionIds") List<String> transactionIds,
                @Param("queryVector") float[] queryVector);

        @org.springframework.data.jpa.repository.Modifying
        @org.springframework.transaction.annotation.Transactional
        @Query("""
               DELETE FROM TransactionEmbeddingEntity e
               WHERE e.transactionId NOT IN (
                   SELECT t.transactionId FROM TransactionEntity t
               )
               """)
        int deleteOrphanedEmbeddings();
}