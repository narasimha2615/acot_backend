package com.domain.analytics.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "market_snapshots")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarketSnapshot {

    @Id
    private UUID id;

    @Column(name = "avg_price")
    private BigDecimal averagePrice;

    @Column(name = "median_price")
    private BigDecimal medianPrice;

    @Column(name = "transaction_volume")
    private Long transactionVolume;

    @Column(name = "quarter_growth")
    private Double quarterGrowth;

    @Column(name = "yoy_growth")
    private Double yoyGrowth;

    @Column(name = "mom_growth")
    private Double momGrowth;

    @Column(name = "luxury_index")
    private Double luxuryIndex;

    private Integer inventory;

    @Column(name = "community_name")
    private String communityName;

    @Column(name = "project_name")
    private String projectName;

    @Column(name = "snapshot_date")
    private LocalDate snapshotDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
