package com.narasimha.ai.transaction.dto;

import java.util.List;

public record SearchIntent(
    String intent,
    String propertyType,
    String transactionType,
    String location,
    String community,
    String subCommunity,
    String developer,
    String project,
    Integer bedrooms,
    Integer bathrooms,
    Double minPrice,
    Double maxPrice,
    String currency,
    Double minArea,
    Double maxArea,
    String areaUnit,
    String completionStatus,
    String furnishing,
    List<String> amenities,
    List<String> keywords,
    Double confidence
) {}
