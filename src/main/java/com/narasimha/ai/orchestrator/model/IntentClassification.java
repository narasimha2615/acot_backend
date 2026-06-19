package com.narasimha.ai.orchestrator.model;

import com.narasimha.ai.transaction.dto.SearchFilters;
import java.util.Map;

/**
 * Wraps classification output including intent, confidence, filters, and metadata.
 */
public record IntentClassification(
        Intent intent,
        Double confidence,
        SearchFilters filters,
        Map<String, Object> metadata
) {}
