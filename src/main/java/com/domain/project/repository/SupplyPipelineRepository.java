package com.domain.project.repository;

import com.domain.project.entity.SupplyPipeline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface SupplyPipelineRepository extends JpaRepository<SupplyPipeline, UUID> {
}
