package com.narasimha.ai.orchestrator.service.impl;

import com.narasimha.ai.orchestrator.model.OrchestratorResponse;
import com.narasimha.ai.orchestrator.service.AIOrchestrator;
import com.narasimha.ai.orchestrator.service.IntentClassifier;
import com.narasimha.ai.orchestrator.strategy.ExecutionStrategy;
import com.narasimha.ai.orchestrator.strategy.StrategyFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

/**
 * Main orchestrator implementation routing classification output to matching strategies.
 */
@Service
public class AIOrchestratorImpl implements AIOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(AIOrchestratorImpl.class);

    private final IntentClassifier intentClassifier;
    private final StrategyFactory strategyFactory;

    /**
     * Constructs AIOrchestratorImpl.
     *
     * @param intentClassifier classification service
     * @param strategyFactory registry to resolve strategy executors
     */
    public AIOrchestratorImpl(IntentClassifier intentClassifier, StrategyFactory strategyFactory) {
        this.intentClassifier = intentClassifier;
        this.strategyFactory = strategyFactory;
    }

    @Override
    public Mono<OrchestratorResponse> orchestrate(String query) {
        long startTime = System.currentTimeMillis();
        return intentClassifier.classify(query)
                .flatMap(classification -> {
                    log.info("Classified intent: {} (confidence: {})", 
                            classification.intent(), classification.confidence());
                    
                    ExecutionStrategy strategy = strategyFactory.getStrategy(classification.intent());
                    return strategy.execute(classification, query)
                            .map(response -> {
                                long timeElapsed = System.currentTimeMillis() - startTime;
                                return response.toBuilder()
                                        .intent(classification.intent().name())
                                        .confidenceScore(classification.confidence())
                                        .executionTimeMs(timeElapsed)
                                        .build();
                            });
                })
                .doOnError(err -> log.error("Orchestrator execution error: {}", err.getMessage()));
    }
}
