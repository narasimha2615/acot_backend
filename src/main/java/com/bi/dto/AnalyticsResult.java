package com.bi.dto;

import com.bi.enums.AnalyticsType;
import com.search.dto.SearchFilters;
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
