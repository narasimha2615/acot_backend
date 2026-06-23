package com.narasimha.ai.orchestrator.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.narasimha.ai.auth.service.CurrentUserService;
import com.narasimha.ai.chat.entity.ConversationContext;
import com.narasimha.ai.chat.service.ConversationMemoryService;
import com.narasimha.ai.chat.service.ConversationSummaryService;
import com.narasimha.ai.orchestrator.model.Intent;
import com.narasimha.ai.orchestrator.model.IntentClassification;
import com.narasimha.ai.orchestrator.model.OrchestratorRequest;
import com.narasimha.ai.orchestrator.model.OrchestratorResponse;
import com.narasimha.ai.orchestrator.service.AIOrchestrator;
import com.narasimha.ai.orchestrator.service.IntentClassifier;
import com.narasimha.ai.orchestrator.service.LLMService;
import com.narasimha.ai.orchestrator.strategy.ExecutionStrategy;
import com.narasimha.ai.orchestrator.strategy.StrategyFactory;
import com.narasimha.ai.orchestrator.validation.ClarificationContext;
import com.narasimha.ai.orchestrator.validation.ClarificationEngine;
import com.narasimha.ai.transaction.dto.SearchFilters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AIOrchestratorImpl implements AIOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(AIOrchestratorImpl.class);

    private final IntentClassifier intentClassifier;
    private final StrategyFactory strategyFactory;
    private final CurrentUserService currentUserService;
    private final ConversationMemoryService conversationMemoryService;
    private final ConversationSummaryService conversationSummaryService;
    private final LLMService llmService;
    private final ObjectMapper objectMapper;
    private final ClarificationEngine clarificationEngine;

    @Value("${search.ranking.threshold.confidence:0.70}")
    private double confidenceThreshold;

    @Value("${search.context.history-size:5}")
    private int historySize;

    public AIOrchestratorImpl(
            IntentClassifier intentClassifier,
            StrategyFactory strategyFactory,
            CurrentUserService currentUserService,
            ConversationMemoryService conversationMemoryService,
            ConversationSummaryService conversationSummaryService,
            LLMService llmService,
            ObjectMapper objectMapper,
            ClarificationEngine clarificationEngine) {
        this.intentClassifier = intentClassifier;
        this.strategyFactory = strategyFactory;
        this.currentUserService = currentUserService;
        this.conversationMemoryService = conversationMemoryService;
        this.conversationSummaryService = conversationSummaryService;
        this.llmService = llmService;
        this.objectMapper = objectMapper;
        this.clarificationEngine = clarificationEngine;
    }

    @Override
    @Transactional
    public Mono<OrchestratorResponse> orchestrate(OrchestratorRequest request) {
        long startTime = System.currentTimeMillis();
        String query = request.getQuery();
        UUID conversationId = request.getConversationId() != null ? request.getConversationId() : UUID.randomUUID();

        log.info("Orchestrating search intelligence for query: '{}', conversation ID: {}", query, conversationId);

        // 1. Fetch current user context
        return currentUserService.getCurrentUserEntity()
                .flatMap(user -> conversationMemoryService.getOrCreateConversation(conversationId, user)
                        .flatMap(conversation -> conversationMemoryService.getContext(conversationId)
                                .flatMap(context -> {
                                    // 2. Load recent history
                                    return conversationMemoryService.getRecentMessages(conversationId, historySize)
                                            .flatMap(recentMessages -> {
                                                 // 3. Detect follow-up query
                                                 boolean isFollowUp = isFollowUpQuery(query, context);
                                                 log.info("Is query follow-up: {}", isFollowUp);

                                                 // 4. Intent & Filter parsing of incoming query
                                                 return intentClassifier.classify(query)
                                                         .flatMap(incomingClassification -> {
                                                             Intent intent = incomingClassification.intent();
                                                             SearchFilters incomingFilters = incomingClassification.filters();

                                                             // 5. Context Resolution (Merge filters if follow-up)
                                                             SearchFilters resolvedFilters;
                                                             Intent resolvedIntent = intent;
                                                             if (isFollowUp) {
                                                                 SearchFilters previousFilters = conversationMemoryService.deserializeFilters(context.getCurrentFilters());
                                                                 resolvedFilters = mergeFilters(previousFilters, incomingFilters);
                                                                 log.info("Merged SearchFilters: {}", resolvedFilters);

                                                                 if (intent == Intent.UNKNOWN || intent == Intent.GENERAL_REAL_ESTATE_CHAT || intent == Intent.COMMUNITY_INFORMATION) {
                                                                     if (context.getLastIntent() != null) {
                                                                         try {
                                                                             Intent prevIntent = Intent.valueOf(context.getLastIntent());
                                                                             if (prevIntent == Intent.PROPERTY_SEARCH || prevIntent == Intent.PROPERTY_RECOMMENDATION) {
                                                                                 resolvedIntent = prevIntent;
                                                                                 log.info("Inherited previous search intent: {}", resolvedIntent);
                                                                             }
                                                                         } catch (Exception ignored) {}
                                                                     }
                                                                 }
                                                             } else {
                                                                 resolvedFilters = incomingFilters;
                                                             }

                                                             final Intent finalIntent = resolvedIntent;

                                                             // 6. Query Rewriting (stores internally)
                                                             return rewriteQuery(query, resolvedFilters)
                                                                     .flatMap(rewritten -> {
                                                                         log.info("Rewritten Query: '{}'", rewritten);

                                                                          // 7. Intent-Aware Clarification Engine Check
                                                                          ClarificationContext clarificationCtx = new ClarificationContext(
                                                                                  finalIntent, resolvedFilters, context, incomingClassification.confidence()
                                                                          );
                                                                          List<String> clarificationQuestions = clarificationEngine.evaluate(clarificationCtx);
                                                                          if (!clarificationQuestions.isEmpty()) {
                                                                              String clarificationAnswer = clarificationEngine.formatClarificationMessage(clarificationQuestions);

                                                                             // Save message logs
                                                                             return conversationMemoryService.saveMessage(conversationId, "user", query, rewritten)
                                                                                     .then(conversationMemoryService.saveMessage(conversationId, "assistant", clarificationAnswer, null))
                                                                                     .then(Mono.fromCallable(() -> {
                                                                                         context.setLastIntent(finalIntent.name());
                                                                                         context.setCurrentFilters(conversationMemoryService.serializeFilters(resolvedFilters));
                                                                                         return context;
                                                                                     }))
                                                                                     .flatMap(ctx -> conversationMemoryService.saveContext(ctx))
                                                                                     .map(savedContext -> {
                                                                                         long timeElapsed = System.currentTimeMillis() - startTime;
                                                                                         return OrchestratorResponse.builder()
                                                                                                 .intent(finalIntent.name())
                                                                                                 .answer(clarificationAnswer)
                                                                                                 .conversationId(conversationId.toString())
                                                                                                 .requiresClarification(true)
                                                                                                 .clarificationQuestions(clarificationQuestions)
                                                                                                 .matchedFilters(resolvedFilters)
                                                                                                 .results(Collections.emptyList())
                                                                                                 .confidenceScore(incomingClassification.confidence())
                                                                                                 .executionTimeMs(timeElapsed)
                                                                                                 .stats(Map.of("executionTimeMs", timeElapsed))
                                                                                                 .build();
                                                                                     });
                                                                         }

                                                                         // Inject rewrittenQuery & summary into classification metadata for strategies
                                                                         Map<String, Object> metadata = new HashMap<>(incomingClassification.metadata());
                                                                         metadata.put("rewrittenQuery", rewritten);
                                                                         metadata.put("conversationSummary", context.getSummary() != null ? context.getSummary() : "");

                                                                         IntentClassification resolvedClassification = new IntentClassification(
                                                                                 finalIntent, incomingClassification.confidence(), resolvedFilters, metadata
                                                                         );

                                                                         // 8. Execute Strategy Search
                                                                         ExecutionStrategy strategy = strategyFactory.getStrategy(finalIntent);
                                                                         return strategy.execute(resolvedClassification, query)
                                                                                 .flatMap(strategyResponse -> {
                                                                                     // Save messages
                                                                                     return conversationMemoryService.saveMessage(conversationId, "user", query, rewritten)
                                                                                             .then(conversationMemoryService.saveMessage(conversationId, "assistant", strategyResponse.getAnswer(), null))
                                                                                             .flatMap(savedMsg -> {
                                                                                                 // Update context filters and results
                                                                                                 context.setLastIntent(finalIntent.name());
                                                                                                 context.setPreviousFilters(context.getCurrentFilters());
                                                                                                 context.setCurrentFilters(conversationMemoryService.serializeFilters(resolvedFilters));

                                                                                                 // Store recent search result IDs
                                                                                                 if (strategyResponse.getData() instanceof List) {
                                                                                                     List<?> list = (List<?>) strategyResponse.getData();
                                                                                                     List<String> ids = list.stream()
                                                                                                             .filter(item -> item instanceof Map)
                                                                                                             .map(item -> (String) ((Map<?, ?>) item).get("transactionId"))
                                                                                                             .filter(Objects::nonNull)
                                                                                                             .limit(5)
                                                                                                             .collect(Collectors.toList());
                                                                                                     try {
                                                                                                         context.setRecentSearchResults(objectMapper.writeValueAsString(ids));
                                                                                                     } catch (Exception ignored) {}
                                                                                                 }

                                                                                                 // 9. Periodically update conversation summary context
                                                                                                 return conversationMemoryService.getRecentMessages(conversationId, historySize)
                                                                                                         .flatMap(messagesToSummarize -> conversationSummaryService.summarizeConversation(conversationId, messagesToSummarize, context.getSummary())
                                                                                                                 .doOnNext(context::setSummary)
                                                                                                                 .then(conversationMemoryService.saveContext(context))
                                                                                                                 .map(savedCtx -> {
                                                                                                                     long timeElapsed = System.currentTimeMillis() - startTime;
                                                                                                                     return strategyResponse.toBuilder()
                                                                                                                             .intent(finalIntent.name())
                                                                                                                             .conversationId(conversationId.toString())
                                                                                                                             .requiresClarification(false)
                                                                                                                             .clarificationQuestions(Collections.emptyList())
                                                                                                                             .results(strategyResponse.getData())
                                                                                                                             .confidenceScore(incomingClassification.confidence())
                                                                                                                             .executionTimeMs(timeElapsed)
                                                                                                                             .stats(Map.of("executionTimeMs", timeElapsed))
                                                                                                                             .build();
                                                                                                                 })
                                                                                                         );
                                                                                             });
                                                                                 });
                                                                     });
                                                         });
                                             });
                                 })
                        )
                )
                .onErrorResume(err -> {
                    log.error("Orchestrator execution error: {}", err.getMessage(), err);
                    long timeElapsed = System.currentTimeMillis() - startTime;
                    return Mono.just(OrchestratorResponse.builder()
                            .answer("An error occurred during search query processing: " + err.getMessage())
                            .conversationId(conversationId.toString())
                            .requiresClarification(false)
                            .executionTimeMs(timeElapsed)
                            .build());
                });
    }

    private boolean isFollowUpQuery(String query, ConversationContext context) {
        if (context != null && context.getCurrentFilters() != null && !context.getCurrentFilters().isBlank()) {
            return true;
        }
        String lc = query.toLowerCase().trim();
        return lc.contains("only") || lc.contains("under") || lc.contains("below") || lc.contains("above")
                || lc.contains("cheaper") || lc.contains("newest") || lc.contains("show more")
                || lc.contains("compare") || lc.contains("ready") || lc.contains("offplan")
                || lc.matches(".*\\d+\\s*(bed|bedroom).*");
    }

    private SearchFilters mergeFilters(SearchFilters previous, SearchFilters incoming) {
        if (previous == null) return incoming;
        return new SearchFilters(
                incoming.propertyType() != null ? incoming.propertyType() : previous.propertyType(),
                incoming.bedrooms() != null ? incoming.bedrooms() : previous.bedrooms(),
                incoming.bathrooms() != null ? incoming.bathrooms() : previous.bathrooms(),
                incoming.community() != null ? incoming.community() : previous.community(),
                incoming.project() != null ? incoming.project() : previous.project(),
                incoming.developer() != null ? incoming.developer() : previous.developer(),
                incoming.minPrice() != null ? incoming.minPrice() : previous.minPrice(),
                incoming.maxPrice() != null ? incoming.maxPrice() : previous.maxPrice(),
                incoming.minArea() != null ? incoming.minArea() : previous.minArea(),
                incoming.maxArea() != null ? incoming.maxArea() : previous.maxArea(),
                incoming.completionStatus() != null ? incoming.completionStatus() : previous.completionStatus(),
                incoming.furnishing() != null ? incoming.furnishing() : previous.furnishing(),
                incoming.amenities() != null && !incoming.amenities().isEmpty() ? incoming.amenities() : previous.amenities(),
                incoming.keywords() != null && !incoming.keywords().isEmpty() ? incoming.keywords() : previous.keywords()
        );
    }

    private Mono<String> rewriteQuery(String query, SearchFilters filters) {
        StringBuilder builder = new StringBuilder();
        if (filters.propertyType() != null) builder.append(filters.propertyType()).append(", ");
        if (filters.community() != null) builder.append(filters.community()).append(", ");
        if (filters.bedrooms() != null) builder.append(filters.bedrooms()).append(" Bedrooms, ");
        if (filters.maxPrice() != null) builder.append("Under ").append(filters.maxPrice()).append(", ");

        String localRewrite = builder.toString();
        if (!localRewrite.isBlank()) {
            if (localRewrite.endsWith(", ")) {
                localRewrite = localRewrite.substring(0, localRewrite.length() - 2);
            }
            return Mono.just(localRewrite);
        }

        String prompt = "Given the user's search query: '" + query + "', rewrite it into a short comma-separated list of key real estate criteria. Return only the rewritten string and nothing else.";
        return llmService.generateText(prompt);
    }

    @Override
    public Flux<OrchestratorResponse> orchestrateStream(OrchestratorRequest request) {
        long startTime = System.currentTimeMillis();
        String query = request.getQuery();
        UUID conversationId = request.getConversationId() != null ? request.getConversationId() : UUID.randomUUID();

        log.info("Orchestrating search intelligence STREAM for query: '{}', conversation ID: {}", query, conversationId);

        StringBuilder accumulatedAnswer = new StringBuilder();
        final List<Object> dataHolder = new ArrayList<>();

        return currentUserService.getCurrentUserEntity()
                .flatMapMany(user -> conversationMemoryService.getOrCreateConversation(conversationId, user)
                        .flatMapMany(conversation -> conversationMemoryService.getContext(conversationId)
                                .flatMapMany(context -> {
                                    // Load recent history
                                    return conversationMemoryService.getRecentMessages(conversationId, historySize)
                                            .flatMapMany(recentMessages -> {
                                                 // Detect follow-up query
                                                 boolean isFollowUp = isFollowUpQuery(query, context);
                                                 log.info("Is query stream follow-up: {}", isFollowUp);

                                                 // Intent & Filter parsing of incoming query
                                                 return intentClassifier.classify(query)
                                                         .flatMapMany(incomingClassification -> {
                                                             Intent intent = incomingClassification.intent();
                                                             SearchFilters incomingFilters = incomingClassification.filters();

                                                             // Context Resolution (Merge filters if follow-up)
                                                             SearchFilters resolvedFilters;
                                                             Intent resolvedIntent = intent;
                                                             if (isFollowUp) {
                                                                 SearchFilters previousFilters = conversationMemoryService.deserializeFilters(context.getCurrentFilters());
                                                                 resolvedFilters = mergeFilters(previousFilters, incomingFilters);
                                                                 log.info("Merged SearchFilters for stream: {}", resolvedFilters);

                                                                 if (intent == Intent.UNKNOWN || intent == Intent.GENERAL_REAL_ESTATE_CHAT || intent == Intent.COMMUNITY_INFORMATION) {
                                                                     if (context.getLastIntent() != null) {
                                                                         try {
                                                                             Intent prevIntent = Intent.valueOf(context.getLastIntent());
                                                                             if (prevIntent == Intent.PROPERTY_SEARCH || prevIntent == Intent.PROPERTY_RECOMMENDATION) {
                                                                                 resolvedIntent = prevIntent;
                                                                                 log.info("Inherited previous search intent for stream: {}", resolvedIntent);
                                                                             }
                                                                         } catch (Exception ignored) {}
                                                                     }
                                                                 }
                                                             } else {
                                                                 resolvedFilters = incomingFilters;
                                                             }

                                                             final Intent finalIntent = resolvedIntent;

                                                             // Query Rewriting
                                                             return rewriteQuery(query, resolvedFilters)
                                                                     .flatMapMany(rewritten -> {
                                                                         log.info("Rewritten Query for stream: '{}'", rewritten);

                                                                          // Intent-Aware Clarification Engine Check
                                                                          ClarificationContext clarificationCtx = new ClarificationContext(
                                                                                  finalIntent, resolvedFilters, context, incomingClassification.confidence()
                                                                          );
                                                                          List<String> clarificationQuestions = clarificationEngine.evaluate(clarificationCtx);
                                                                          if (!clarificationQuestions.isEmpty()) {
                                                                              String clarificationAnswer = clarificationEngine.formatClarificationMessage(clarificationQuestions);

                                                                             // Save message logs and context, then return single event
                                                                             return conversationMemoryService.saveMessage(conversationId, "user", query, rewritten)
                                                                                     .then(conversationMemoryService.saveMessage(conversationId, "assistant", clarificationAnswer, null))
                                                                                     .then(Mono.fromCallable(() -> {
                                                                                         context.setLastIntent(finalIntent.name());
                                                                                         context.setCurrentFilters(conversationMemoryService.serializeFilters(resolvedFilters));
                                                                                         return context;
                                                                                     }))
                                                                                     .flatMap(ctx -> conversationMemoryService.saveContext(ctx))
                                                                                     .flatMapMany(savedContext -> {
                                                                                         long timeElapsed = System.currentTimeMillis() - startTime;
                                                                                         return Flux.just(OrchestratorResponse.builder()
                                                                                                 .intent(finalIntent.name())
                                                                                                 .answer(clarificationAnswer)
                                                                                                 .conversationId(conversationId.toString())
                                                                                                 .requiresClarification(true)
                                                                                                 .clarificationQuestions(clarificationQuestions)
                                                                                                 .matchedFilters(resolvedFilters)
                                                                                                 .results(Collections.emptyList())
                                                                                                 .confidenceScore(incomingClassification.confidence())
                                                                                                 .executionTimeMs(timeElapsed)
                                                                                                 .stats(Map.of("executionTimeMs", timeElapsed))
                                                                                                 .build());
                                                                                     });
                                                                          }

                                                                          // Inject metadata
                                                                          Map<String, Object> metadata = new HashMap<>(incomingClassification.metadata());
                                                                          metadata.put("rewrittenQuery", rewritten);
                                                                          metadata.put("conversationSummary", context.getSummary() != null ? context.getSummary() : "");

                                                                          IntentClassification resolvedClassification = new IntentClassification(
                                                                                  finalIntent, incomingClassification.confidence(), resolvedFilters, metadata
                                                                          );

                                                                          // Execute Strategy Stream
                                                                          ExecutionStrategy strategy = strategyFactory.getStrategy(finalIntent);
                                                                          return strategy.executeStream(resolvedClassification, query)
                                                                                  .doOnNext(response -> {
                                                                                      if (response.getAnswer() != null) {
                                                                                          accumulatedAnswer.append(response.getAnswer());
                                                                                      }
                                                                                      if (response.getData() != null) {
                                                                                          dataHolder.add(response.getData());
                                                                                      }
                                                                                  })
                                                                                  .map(response -> {
                                                                                      long timeElapsed = System.currentTimeMillis() - startTime;
                                                                                      OrchestratorResponse.Builder builder = response.toBuilder()
                                                                                              .conversationId(conversationId.toString())
                                                                                              .requiresClarification(false)
                                                                                              .clarificationQuestions(Collections.emptyList())
                                                                                              .confidenceScore(incomingClassification.confidence())
                                                                                              .executionTimeMs(timeElapsed);
                                                                                      
                                                                                      if (response.getIntent() == null) {
                                                                                          builder.intent(finalIntent.name());
                                                                                      }
                                                                                      return builder.build();
                                                                                  })
                                                                                  .concatWith(
                                                                                          // Save memory & context asynchronously on stream completion
                                                                                          Mono.defer(() -> {
                                                                                              return conversationMemoryService.saveMessage(conversationId, "user", query, rewritten)
                                                                                                      .then(conversationMemoryService.saveMessage(conversationId, "assistant", accumulatedAnswer.toString(), null))
                                                                                                      .flatMap(savedMsg -> {
                                                                                                          context.setLastIntent(finalIntent.name());
                                                                                                          context.setPreviousFilters(context.getCurrentFilters());
                                                                                                          context.setCurrentFilters(conversationMemoryService.serializeFilters(resolvedFilters));

                                                                                                          if (!dataHolder.isEmpty() && dataHolder.get(0) instanceof List) {
                                                                                                              List<?> list = (List<?>) dataHolder.get(0);
                                                                                                              List<String> ids = list.stream()
                                                                                                                      .filter(item -> item instanceof Map)
                                                                                                                      .map(item -> (String) ((Map<?, ?>) item).get("transactionId"))
                                                                                                                      .filter(Objects::nonNull)
                                                                                                                      .limit(5)
                                                                                                                      .collect(Collectors.toList());
                                                                                                              try {
                                                                                                                  context.setRecentSearchResults(objectMapper.writeValueAsString(ids));
                                                                                                              } catch (Exception ignored) {}
                                                                                                          }

                                                                                                          return conversationMemoryService.getRecentMessages(conversationId, historySize)
                                                                                                                  .flatMap(messagesToSummarize -> conversationSummaryService.summarizeConversation(conversationId, messagesToSummarize, context.getSummary())
                                                                                                                          .doOnNext(context::setSummary)
                                                                                                                          .then(conversationMemoryService.saveContext(context))
                                                                                                                  );
                                                                                                      })
                                                                                                      .then(Mono.<OrchestratorResponse>empty());
                                                                                          })
                                                                                  );
                                                                      });
                                                         });
                                             });
                                 })
                        )
                )
                .onErrorResume(err -> {
                    log.error("Orchestrator stream execution error: {}", err.getMessage(), err);
                    long timeElapsed = System.currentTimeMillis() - startTime;
                    return Flux.just(OrchestratorResponse.builder()
                            .answer("An error occurred during search query processing: " + err.getMessage())
                            .conversationId(conversationId.toString())
                            .requiresClarification(false)
                            .executionTimeMs(timeElapsed)
                            .build());
                });
    }

    @Override
    public Mono<Map<String, Object>> getConversationHistory() {
        return currentUserService.getCurrentUserId()
                .flatMap(userId -> conversationMemoryService.getConversationHistory(userId));
    }

    @Override
    public Mono<Void> clearConversationHistory() {
        return currentUserService.getCurrentUserId()
                .flatMap(userId -> conversationMemoryService.clearConversationHistory(userId));
    }

}
