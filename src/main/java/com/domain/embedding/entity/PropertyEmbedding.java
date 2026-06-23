package com.domain.embedding.entity;

import com.domain.property.entity.Property;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "property_embeddings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyEmbedding extends BaseEmbedding {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;
}
