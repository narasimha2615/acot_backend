package com.narasimha.ai.transaction.dto;

import java.util.List;

public record ParsedQuery(
    String query,
    SearchIntent intent,
    SearchFilters filters,
    String semanticQuery,
    List<String> comparisonTargets
) {}
