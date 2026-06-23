package com.domain.property.repository;

import com.domain.property.entity.PropertyStatistics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PropertyStatisticsRepository extends JpaRepository<PropertyStatistics, UUID> {
    Optional<PropertyStatistics> findByProperty_Id(UUID propertyId);
}
