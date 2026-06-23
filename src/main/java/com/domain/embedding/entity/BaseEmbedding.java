package com.domain.embedding.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Array;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@MappedSuperclass
@Getter
@Setter
public abstract class BaseEmbedding {

    @Id
    private UUID id;

    @JdbcTypeCode(SqlTypes.VECTOR)
    @Array(length = 3072)
    @Column(nullable = false)
    private float[] embedding;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(name = "model_name")
    private String modelName;

    @Column(name = "embedding_version")
    private String embeddingVersion;

    @Column(name = "last_embedded_at")
    private LocalDateTime lastEmbeddedAt;

    @PrePersist
    protected void onCreate() {
        this.lastEmbeddedAt = LocalDateTime.now();
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.lastEmbeddedAt = LocalDateTime.now();
    }
}
