package com.narasimha.ai.auth.service;

import com.narasimha.ai.auth.dto.AgentVerificationRequest;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface AgentVerificationService {
    Mono<Void> submitVerification(AgentVerificationRequest request);
    Mono<Void> approveVerification(UUID verificationId, String adminUserEmail);
    Mono<Void> rejectVerification(UUID verificationId, String adminUserEmail);
}
