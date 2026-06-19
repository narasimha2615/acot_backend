package com.narasimha.ai.orchestrator.strategy;

import com.narasimha.ai.orchestrator.model.Intent;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Factory class to resolve matching ExecutionStrategy for an Intent.
 */
@Component
public class StrategyFactory {

    private final List<ExecutionStrategy> strategies;

    /**
     * Constructs StrategyFactory and auto-wires all strategy beans.
     *
     * @param strategies list of available execution strategies
     */
    public StrategyFactory(List<ExecutionStrategy> strategies) {
        this.strategies = strategies;
    }

    /**
     * Resolves the strategy for the given intent.
     *
     * @param intent target intent
     * @return ExecutionStrategy implementation
     * @throws IllegalArgumentException if no supporting strategy is found
     */
    public ExecutionStrategy getStrategy(Intent intent) {
        return strategies.stream()
                .filter(strategy -> strategy.supports(intent))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No execution strategy found for intent: " + intent));
    }
}
