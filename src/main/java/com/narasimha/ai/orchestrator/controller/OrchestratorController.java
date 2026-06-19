package com.narasimha.ai.orchestrator.controller;

import com.narasimha.ai.orchestrator.model.OrchestratorResponse;
import com.narasimha.ai.orchestrator.service.AIOrchestrator;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Map;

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
     * @param request body containing the user's question query
     * @return unified OrchestratorResponse model
     */
    @PostMapping("/orchestrate")
    public Mono<OrchestratorResponse> orchestrate(@RequestBody Map<String, String> request) {
        String query = request.get("query");
        if (query == null || query.isBlank()) {
            return Mono.error(new IllegalArgumentException("Query cannot be empty"));
        }
        return orchestrator.orchestrate(query)
                .subscribeOn(Schedulers.boundedElastic());
    }
}
