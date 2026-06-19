package com.narasimha.ai.orchestrator.controller;

import com.narasimha.ai.orchestrator.model.OrchestratorRequest;
import com.narasimha.ai.orchestrator.model.OrchestratorResponse;
import com.narasimha.ai.orchestrator.service.AIOrchestrator;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * Main entrance endpoint controller for all STRATA AI queries.
 */
@RestController
@RequestMapping("/api")
public class OrchestratorController {

    private final AIOrchestrator orchestrator;

    /**
     * Constructs OrchestratorController.
     *
     * @param orchestrator central AI orchestrator service
     */
    public OrchestratorController(AIOrchestrator orchestrator) {
        this.orchestrator = orchestrator;
    }

    /**
     * POST /api/orchestrate — Accepts natural language questions, runs classification,
     * strategy execution, dynamic context building, and response synthesis.
     * Mapped to boundedElastic to run blocking I/O and query operations off Netty threads.
     *
     * @param request body containing the user's question query and optional conversation ID
     * @return unified OrchestratorResponse model
     */
    @PostMapping("/orchestrate")
    public Mono<OrchestratorResponse> orchestrate(@Valid @RequestBody OrchestratorRequest request) {
        return orchestrator.orchestrate(request)
                .subscribeOn(Schedulers.boundedElastic());
    }
}
