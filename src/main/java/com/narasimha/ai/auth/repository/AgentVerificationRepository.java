package com.narasimha.ai.auth.repository;

import com.narasimha.ai.auth.entity.AgentVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AgentVerificationRepository extends JpaRepository<AgentVerification, UUID> {
    Optional<AgentVerification> findByUserId(UUID userId);
    Optional<AgentVerification> findByReraNumber(String reraNumber);
}
