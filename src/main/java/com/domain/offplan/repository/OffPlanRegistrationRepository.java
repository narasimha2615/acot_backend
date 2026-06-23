package com.domain.offplan.repository;

import com.domain.offplan.entity.OffPlanRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface OffPlanRegistrationRepository extends JpaRepository<OffPlanRegistration, UUID> {
}
