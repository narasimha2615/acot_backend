package com.narasimha.ai.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PropertyMatchDto(
    String transactionId,
    String source,
    String community,
    String project,
    String propertyType,
    Integer bedrooms,
    Double sizeSqft,
    BigDecimal price,
    Double pricePerSqft,
    LocalDate transactionDate,
    Double score,
    List<String> highlights,
    List<String> matchedFilters
) {}
