package com.narasimha.ai.bi.dto;

import com.narasimha.ai.bi.enums.AnalyticsType;
import com.narasimha.ai.transaction.dto.SearchFilters;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Reusable analytics result model representing every analytics execution.
 */
public record AnalyticsResult(
        AnalyticsType type,
        SearchFilters filters,
        Map<String, Object> calculatedMetrics,
        Map<String, Object> supportingStats,
        Double confidence,
        LocalDateTime timestamp) {
}
