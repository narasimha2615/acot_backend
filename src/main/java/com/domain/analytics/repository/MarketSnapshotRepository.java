package com.domain.analytics.repository;

import com.domain.analytics.entity.MarketSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface MarketSnapshotRepository extends JpaRepository<MarketSnapshot, UUID> {
}
