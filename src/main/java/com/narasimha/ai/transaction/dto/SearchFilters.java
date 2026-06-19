package com.narasimha.ai.transaction.dto;

import java.util.List;

public record SearchFilters(
    String propertyType,
    Integer bedrooms,
    Integer bathrooms,
    String community,
    String project,
    String developer,
    Double minPrice,
    Double maxPrice,
    Double minArea,
    Double maxArea,
    String completionStatus,
    String furnishing,
    List<String> amenities,
    List<String> keywords
) {}
