package com.narasimha.ai.orchestrator.strategy;

import com.narasimha.ai.orchestrator.model.Intent;
import com.narasimha.ai.orchestrator.model.IntentClassification;
import com.narasimha.ai.orchestrator.model.OrchestratorResponse;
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
     * Checks if this strategy supports the given intent.
     *
     * @param intent the intent enum type
     * @return true if supported, false otherwise
     */
    boolean supports(Intent intent);
}
