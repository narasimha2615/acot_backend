package com.narasimha.ai.orchestrator.strategy;

import com.narasimha.ai.orchestrator.model.Intent;
import com.narasimha.ai.orchestrator.model.IntentClassification;
import com.narasimha.ai.orchestrator.model.OrchestratorResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Strategy interface to execute AI orchestrator workflows matching specific intents.
 */
public interface ExecutionStrategy {

    /**
     * Executes the strategy mapping to the intent.
     *
     * @param classification parsed classification details
     * @param query raw input query
     * @return unified OrchestratorResponse wrapped in Mono
     */
    Mono<OrchestratorResponse> execute(IntentClassification classification, String query);

    /**
     * Executes the strategy mapping to the intent as a stream.
     *
     * @param classification parsed classification details
     * @param query raw input query
     * @return unified OrchestratorResponse objects wrapped in Flux
     */
    default Flux<OrchestratorResponse> executeStream(IntentClassification classification, String query) {
        return execute(classification, query).flux();
    }

    /**
     * Checks if this strategy supports the given intent.
     *
     * @param intent the intent enum type
     * @return true if supported, false otherwise
     */
    boolean supports(Intent intent);
}
