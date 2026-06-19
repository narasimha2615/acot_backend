package com.narasimha.ai.transaction.search;

import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Registry mapping search intents to their corresponding SearchStrategy implementations.
 */
@Component
public class SearchStrategyRegistry {

    private final List<SearchStrategy> strategies;

    /**
     * Constructs SearchStrategyRegistry and auto-wires all available strategy beans.
     *
     * @param strategies list of registered strategy implementations
     */
    public SearchStrategyRegistry(List<SearchStrategy> strategies) {
        this.strategies = strategies;
    }

    /**
     * Retrieves the strategy associated with the given search intent.
     *
     * @param intent search intent string
     * @return matching SearchStrategy instance
     * @throws IllegalArgumentException if no supporting strategy is found
     */
    public SearchStrategy getStrategy(String intent) {
        return strategies.stream()
                .filter(strategy -> strategy.supports(intent))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No search strategy found for intent: " + intent));
    }
}
