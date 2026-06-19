package com.narasimha.ai.auth.controller;

import com.narasimha.ai.auth.dto.AgentVerificationRequest;
import com.narasimha.ai.auth.dto.ApiResponse;
import com.narasimha.ai.auth.service.AgentVerificationService;
import com.narasimha.ai.auth.service.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequestMapping("/api/verification")
public class AgentVerificationController {

    private final AgentVerificationService agentVerificationService;
    private final CurrentUserService currentUserService;

    public AgentVerificationController(
            AgentVerificationService agentVerificationService,
            CurrentUserService currentUserService) {
        this.agentVerificationService = agentVerificationService;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/submit")
    public Mono<ApiResponse<Void>> submitVerification(@Valid @RequestBody AgentVerificationRequest request) {
        return agentVerificationService.submitVerification(request)
                .then(Mono.fromCallable(() -> ApiResponse.success(null, "Agent verification submitted successfully")));
    }

    @PostMapping("/{id}/approve")
    public Mono<ApiResponse<Void>> approveVerification(@PathVariable UUID id) {
        return currentUserService.getCurrentUserEmail()
                .flatMap(adminEmail -> agentVerificationService.approveVerification(id, adminEmail))
                .then(Mono.fromCallable(() -> ApiResponse.success(null, "Agent verification approved successfully")));
    }

    @PostMapping("/{id}/reject")
    public Mono<ApiResponse<Void>> rejectVerification(@PathVariable UUID id) {
        return currentUserService.getCurrentUserEmail()
                .flatMap(adminEmail -> agentVerificationService.rejectVerification(id, adminEmail))
                .then(Mono.fromCallable(() -> ApiResponse.success(null, "Agent verification rejected successfully")));
    }
}
