package com.narasimha.ai.transaction.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Array;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Arrays;

@Entity
@Table(name = "transaction_embeddings")
public class TransactionEmbeddingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String transactionId;

    @Column(columnDefinition = "TEXT")
    private String content;

    @JdbcTypeCode(SqlTypes.VECTOR)
    @Array(length = 3072)
    private float[] embedding;

    private LocalDateTime createdAt;

    // Default Constructor
    public TransactionEmbeddingEntity() {
    }

    // All Args Constructor
    public TransactionEmbeddingEntity(
            Long id,
            String transactionId,
            String content,
            float[] embedding,
            LocalDateTime createdAt) {

        this.id = id;
        this.transactionId = transactionId;
        this.content = content;
        this.embedding = embedding;
        this.createdAt = createdAt;
    }

    // Getters

    public Long getId() {
        return id;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getContent() {
        return content;
    }

    public float[] getEmbedding() {
        return embedding;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Setters

    public void setId(Long id) {
        this.id = id;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setEmbedding(float[] embedding) {
        this.embedding = embedding;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "TransactionEmbeddingEntity{" +
                "id=" + id +
                ", transactionId='" + transactionId + '\'' +
                ", content='" + content + '\'' +
                ", embedding=" + Arrays.toString(embedding) +
                ", createdAt=" + createdAt +
                '}';
    }
}