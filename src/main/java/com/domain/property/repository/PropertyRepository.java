package com.domain.property.repository;

import com.domain.property.entity.Property;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PropertyRepository extends JpaRepository<Property, UUID>, JpaSpecificationExecutor<Property> {
    List<Property> findByCommunity_IdAndProject_IdAndPropertyTypeAndBedroomsAndBuiltUpArea(
            UUID communityId, UUID projectId, String propertyType, Integer bedrooms, Double builtUpArea);

    @org.springframework.data.jpa.repository.Query("SELECT p FROM Property p LEFT JOIN FETCH p.community LEFT JOIN FETCH p.project LEFT JOIN FETCH p.developer")
    List<Property> findAllWithRelations();
}
