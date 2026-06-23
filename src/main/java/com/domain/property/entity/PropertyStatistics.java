package com.domain.property.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "property_statistics")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyStatistics {

    @Id
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;

    @Column(name = "avg_price")
    private BigDecimal avgPrice;

    @Column(name = "avg_price_per_sqft")
    private Double avgPricePerSqft;

    @Column(name = "rental_yield")
    private Double rentalYield;

    @Column(name = "vacancy_rate")
    private Double vacancyRate;

    private Double roi;

    @Column(name = "transaction_count")
    private Integer transactionCount;

    @Column(name = "rent_count")
    private Integer rentCount;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.updatedAt = LocalDateTime.now();
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
