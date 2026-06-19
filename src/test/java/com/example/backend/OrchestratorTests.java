package com.example.backend;

import com.narasimha.ai.dto.SearchFilters;
import com.narasimha.ai.orchestrator.model.Intent;
import com.narasimha.ai.orchestrator.model.IntentClassification;
import com.narasimha.ai.orchestrator.model.OrchestratorResponse;
import com.narasimha.ai.orchestrator.service.AIOrchestrator;
import com.narasimha.ai.orchestrator.service.IntentClassifier;
import com.narasimha.ai.orchestrator.service.impl.AIOrchestratorImpl;
import com.narasimha.ai.orchestrator.strategy.ExecutionStrategy;
import com.narasimha.ai.orchestrator.strategy.StrategyFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Collections;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class OrchestratorTests {

    private IntentClassifier intentClassifier;
    private StrategyFactory strategyFactory;
    private ExecutionStrategy executionStrategy;
    private AIOrchestrator orchestrator;

    @BeforeEach
    void setUp() {
        intentClassifier = Mockito.mock(IntentClassifier.class);
        strategyFactory = Mockito.mock(StrategyFactory.class);
        executionStrategy = Mockito.mock(ExecutionStrategy.class);
        orchestrator = new AIOrchestratorImpl(intentClassifier, strategyFactory);
    }

    @Test
    void testOrchestrateFlow() {
        String query = "Show me apartments in Downtown Dubai under 3M";
        SearchFilters mockFilters = new SearchFilters("APARTMENT", null, null, "Downtown Dubai", null, null, null, 3000000.0, null, null, null, null, Collections.emptyList(), Collections.emptyList());
        IntentClassification mockClassification = new IntentClassification(Intent.PROPERTY_SEARCH, 0.95, mockFilters, new HashMap<>());

        OrchestratorResponse mockResponse = OrchestratorResponse.builder()
                .answer("Here are the properties.")
                .data(Collections.emptyList())
                .highlights(Collections.singletonList("Top match"))
                .matchedFilters(mockFilters)
                .build();

        when(intentClassifier.classify(query)).thenReturn(Mono.just(mockClassification));
        when(strategyFactory.getStrategy(Intent.PROPERTY_SEARCH)).thenReturn(executionStrategy);
        when(executionStrategy.execute(any(IntentClassification.class), eq(query))).thenReturn(Mono.just(mockResponse));

        Mono<OrchestratorResponse> resultMono = orchestrator.orchestrate(query);

        StepVerifier.create(resultMono)
                .assertNext(response -> {
                    assertEquals("PROPERTY_SEARCH", response.getIntent());
                    assertEquals("Here are the properties.", response.getAnswer());
                    assertEquals(0.95, response.getConfidenceScore());
                    assertEquals("Downtown Dubai", response.getMatchedFilters().community());
                })
                .verifyComplete();
    }
}
