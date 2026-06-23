package com.narasimha.ai.bi.dto;

import com.narasimha.ai.bi.enums.AnalyticsType;
import com.narasimha.ai.transaction.dto.SearchFilters;
import java.util.Map;
import java.util.Set;

/**
 * Structured input request parameters for the Business Intelligence (BI) Engine.
 */
public record AnalyticsRequest(
    Set<AnalyticsType> types,
    SearchFilters filters,
    Map<String, Object> options
) {}
