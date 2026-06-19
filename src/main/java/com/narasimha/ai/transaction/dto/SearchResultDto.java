package com.narasimha.ai.transaction.dto;

import java.util.List;
import java.util.Map;

public record SearchResultDto(
    String answer,
    List<PropertyMatchDto> results,
    SearchFilters matchedFilters,
    Map<String, Object> stats
) {}
