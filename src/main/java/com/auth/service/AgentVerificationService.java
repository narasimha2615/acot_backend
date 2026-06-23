package com.auth.service;

import com.auth.dto.AgentVerificationRequest;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface AgentVerificationService {
    Mono<Void> submitVerification(AgentVerificationRequest request);
    void approveVerification(UUID verificationId, String adminUserEmail);
    void rejectVerification(UUID verificationId, String adminUserEmail);
}
