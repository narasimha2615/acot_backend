package com.example.backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.narasimha.ai.auth.service.CurrentUserService;
import com.narasimha.ai.chat.service.ConversationMemoryService;
import com.narasimha.ai.chat.service.ConversationSummaryService;
import com.narasimha.ai.orchestrator.model.OrchestratorRequest;
import com.narasimha.ai.orchestrator.service.LLMService;
import com.narasimha.ai.orchestrator.model.OrchestratorResponse;
import com.narasimha.ai.orchestrator.service.AIOrchestrator;
import com.narasimha.ai.orchestrator.service.IntentClassifier;
import com.narasimha.ai.orchestrator.service.impl.AIOrchestratorImpl;
import com.narasimha.ai.orchestrator.strategy.ExecutionStrategy;
import com.narasimha.ai.orchestrator.strategy.StrategyFactory;
import com.narasimha.ai.transaction.dto.SearchFilters;
import com.narasimha.ai.orchestrator.model.Intent;
import com.narasimha.ai.orchestrator.model.IntentClassification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Collections;
import java.util.HashMap;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

class OrchestratorTests {

    private IntentClassifier intentClassifier;
    private StrategyFactory strategyFactory;
    private ExecutionStrategy executionStrategy;
    private CurrentUserService currentUserService;
    private ConversationMemoryService conversationMemoryService;
    private ConversationSummaryService conversationSummaryService;
    private LLMService llmService;
    private ObjectMapper objectMapper;
    private com.narasimha.ai.orchestrator.validation.ClarificationEngine clarificationEngine;
    private AIOrchestrator orchestrator;

    @BeforeEach
    void setUp() {
        intentClassifier = Mockito.mock(IntentClassifier.class);
        strategyFactory = Mockito.mock(StrategyFactory.class);
        executionStrategy = Mockito.mock(ExecutionStrategy.class);
        currentUserService = Mockito.mock(CurrentUserService.class);
        conversationMemoryService = Mockito.mock(ConversationMemoryService.class);
        conversationSummaryService = Mockito.mock(ConversationSummaryService.class);
        llmService = Mockito.mock(LLMService.class);
        clarificationEngine = Mockito.mock(com.narasimha.ai.orchestrator.validation.ClarificationEngine.class);
        objectMapper = new ObjectMapper();

        orchestrator = new AIOrchestratorImpl(
                intentClassifier,
                strategyFactory,
                currentUserService,
                conversationMemoryService,
                conversationSummaryService,
                llmService,
                objectMapper,
                clarificationEngine
        );
    }

    @Test
    void testOrchestrateFlow() {
        String query = "Show me apartments in Downtown Dubai under 3M";
        UUID convId = UUID.randomUUID();
        OrchestratorRequest request = new OrchestratorRequest(query, convId);

        SearchFilters mockFilters = new SearchFilters("APARTMENT", null, null, "Downtown Dubai", null, null, null, 3000000.0, null, null, null, null, Collections.emptyList(), Collections.emptyList());
        IntentClassification mockClassification = new IntentClassification(Intent.PROPERTY_SEARCH, 0.95, mockFilters, new HashMap<>());

        OrchestratorResponse mockResponse = OrchestratorResponse.builder()
                .answer("Here are the properties.")
                .data(Collections.emptyList())
                .highlights(Collections.singletonList("Top match"))
                .matchedFilters(mockFilters)
                .build();

        com.narasimha.ai.auth.entity.User mockUser = com.narasimha.ai.auth.entity.User.builder()
                .id(UUID.randomUUID())
                .firstName("test")
                .lastName("user")
                .email("test@example.com")
                .build();

        com.narasimha.ai.chat.entity.Conversation mockConv = com.narasimha.ai.chat.entity.Conversation.builder()
                .id(convId)
                .user(mockUser)
                .build();

        com.narasimha.ai.chat.entity.ConversationContext mockCtx = com.narasimha.ai.chat.entity.ConversationContext.builder()
                .id(convId)
                .conversation(mockConv)
                .build();

        when(currentUserService.getCurrentUserEntity()).thenReturn(Mono.just(mockUser));
        when(conversationMemoryService.getOrCreateConversation(eq(convId), any(com.narasimha.ai.auth.entity.User.class))).thenReturn(Mono.just(mockConv));
        when(conversationMemoryService.getContext(eq(convId))).thenReturn(Mono.just(mockCtx));
        when(conversationMemoryService.getRecentMessages(eq(convId), anyInt())).thenReturn(Mono.just(Collections.emptyList()));
        when(conversationMemoryService.serializeFilters(any())).thenReturn("{}");
        when(conversationMemoryService.deserializeFilters(any())).thenReturn(mockFilters);

        when(clarificationEngine.evaluate(any())).thenReturn(Collections.emptyList());
        when(intentClassifier.classify(query)).thenReturn(Mono.just(mockClassification));
        when(strategyFactory.getStrategy(Intent.PROPERTY_SEARCH)).thenReturn(executionStrategy);
        when(executionStrategy.execute(any(IntentClassification.class), eq(query))).thenReturn(Mono.just(mockResponse));

        // Mock saveMessage, saveContext, summarize
        when(conversationMemoryService.saveMessage(eq(convId), any(), any(), any())).thenReturn(Mono.just(new com.narasimha.ai.chat.entity.Message()));
        when(conversationMemoryService.saveContext(any())).thenReturn(Mono.just(mockCtx));
        when(conversationSummaryService.summarizeConversation(eq(convId), any(), any())).thenReturn(Mono.just("mock summary"));

        Mono<OrchestratorResponse> resultMono = orchestrator.orchestrate(request);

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
