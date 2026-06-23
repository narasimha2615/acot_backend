package com.domain.property.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyDto {
    private UUID id;
    private UUID projectId;
    private String projectName;
    private UUID communityId;
    private String communityName;
    private UUID developerId;
    private String developerName;
    private String unitNumber;
    private String propertyType;
    private Integer bedrooms;
    private Integer bathrooms;
    private Integer parking;
    private String floor;
    private Double builtUpArea;
    private Double plotArea;
    private Boolean furnished;
    private String completionStatus;
    private Double latitude;
    private Double longitude;
    private List<String> amenities;

    // Aggregated statistics details (if loaded)
    private BigDecimal avgPrice;
    private Double avgPricePerSqft;
    private Double rentalYield;
    private Double vacancyRate;
    private Double roi;

    // AI Summary
    private String aiSummary;
    private String aiKeywords;
}
