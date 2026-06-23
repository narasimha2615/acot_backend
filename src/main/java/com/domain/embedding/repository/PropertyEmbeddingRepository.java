package com.domain.embedding.repository;

import com.domain.embedding.entity.PropertyEmbedding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PropertyEmbeddingRepository extends JpaRepository<PropertyEmbedding, UUID> {
    Optional<PropertyEmbedding> findByProperty_Id(UUID propertyId);

    @Query(value = """
            SELECT * FROM property_embeddings
            ORDER BY embedding <=> CAST(:queryVector AS vector)
            LIMIT 20
            """, nativeQuery = true)
    List<PropertyEmbedding> findTop20SimilarEmbeddings(@Param("queryVector") float[] queryVector);

    @Query(value = """
            SELECT * FROM property_embeddings
            WHERE property_id IN (:propertyIds)
            ORDER BY embedding <=> CAST(:queryVector AS vector)
            LIMIT 20
            """, nativeQuery = true)
    List<PropertyEmbedding> findSimilaritiesForPropertyIds(
            @Param("propertyIds") List<UUID> propertyIds,
            @Param("queryVector") float[] queryVector);
}
