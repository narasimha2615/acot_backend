package com.narasimha.ai.orchestrator.service;

import com.narasimha.ai.orchestrator.model.OrchestratorRequest;
import com.narasimha.ai.orchestrator.model.OrchestratorResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.Map;

/**
 * Interface for the main central AI intelligence entry point of STRATA.
 */
public interface AIOrchestrator {

    /**
     * Entry point to run full AI orchestration pipeline on user natural language query.
     *
     * @param request query request containing query text and optional conversation ID
     * @return unified response with answer and metadata wrapped in Mono
     */
    Mono<OrchestratorResponse> orchestrate(OrchestratorRequest request);

    /**
     * Entry point to run full AI orchestration pipeline on user natural language query with streaming.
     *
     * @param request query request containing query text and optional conversation ID
     * @return unified response with answer and metadata wrapped in Flux
     */
    Flux<OrchestratorResponse> orchestrateStream(OrchestratorRequest request);
    Mono<Map<String, Object>> getConversationHistory();
    Mono<Void> clearConversationHistory();
}
