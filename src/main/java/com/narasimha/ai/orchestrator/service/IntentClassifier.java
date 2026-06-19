package com.narasimha.ai.orchestrator.service;

import com.narasimha.ai.orchestrator.model.IntentClassification;
import reactor.core.publisher.Mono;

/**
 * Service representing the AI Intent Classifier and Entity Extractor.
 */
public interface IntentClassifier {

    /**
     * Analyzes the natural language query, detects the intent, and extracts structured filters.
     *
     * @param query raw input query
     * @return IntentClassification data containing parsed intent and filters
     */
    Mono<IntentClassification> classify(String query);
}
