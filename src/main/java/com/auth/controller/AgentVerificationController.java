package com.auth.controller;

import com.auth.dto.AgentVerificationRequest;
import com.auth.dto.ApiResponse;
import com.auth.service.AgentVerificationService;
import com.auth.service.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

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
                .flatMap(adminEmail -> Mono.<Void>fromRunnable(() -> agentVerificationService.approveVerification(id, adminEmail))
                        .subscribeOn(Schedulers.boundedElastic()))
                .then(Mono.fromCallable(() -> ApiResponse.success(null, "Agent verification approved successfully")));
    }

    @PostMapping("/{id}/reject")
    public Mono<ApiResponse<Void>> rejectVerification(@PathVariable UUID id) {
        return currentUserService.getCurrentUserEmail()
                .flatMap(adminEmail -> Mono.<Void>fromRunnable(() -> agentVerificationService.rejectVerification(id, adminEmail))
                        .subscribeOn(Schedulers.boundedElastic()))
                .then(Mono.fromCallable(() -> ApiResponse.success(null, "Agent verification rejected successfully")));
    }
}
