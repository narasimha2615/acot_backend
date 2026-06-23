package com.domain.property.repository;

import com.domain.property.entity.PropertyAiSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PropertyAiSummaryRepository extends JpaRepository<PropertyAiSummary, UUID> {
    Optional<PropertyAiSummary> findByProperty_Id(UUID propertyId);
}
