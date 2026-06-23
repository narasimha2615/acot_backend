package com.domain.property.mapper;

import com.domain.property.dto.PropertyDto;
import com.domain.property.entity.Amenity;
import com.domain.property.entity.Property;
import com.domain.property.entity.PropertyAiSummary;
import com.domain.property.entity.PropertyStatistics;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.stream.Collectors;

@Component
public class PropertyMapper {

    public PropertyDto toDto(Property entity, PropertyStatistics stats, PropertyAiSummary aiSummary) {
        if (entity == null) return null;
        PropertyDto.PropertyDtoBuilder builder = PropertyDto.builder()
                .id(entity.getId())
                .projectId(entity.getProject() != null ? entity.getProject().getId() : null)
                .projectName(entity.getProject() != null ? entity.getProject().getProjectName() : null)
                .communityId(entity.getCommunity() != null ? entity.getCommunity().getId() : null)
                .communityName(entity.getCommunity() != null ? entity.getCommunity().getName() : null)
                .developerId(entity.getDeveloper() != null ? entity.getDeveloper().getId() : null)
                .developerName(entity.getDeveloper() != null ? entity.getDeveloper().getName() : null)
                .unitNumber(entity.getUnitNumber())
                .propertyType(entity.getPropertyType())
                .bedrooms(entity.getBedrooms())
                .bathrooms(entity.getBathrooms())
                .parking(entity.getParking())
                .floor(entity.getFloor())
                .builtUpArea(entity.getBuiltUpArea())
                .plotArea(entity.getPlotArea())
                .furnished(entity.getFurnished())
                .completionStatus(entity.getCompletionStatus())
                .latitude(entity.getLatitude())
                .longitude(entity.getLongitude())
                .amenities(entity.getAmenities() != null ? 
                        entity.getAmenities().stream().map(Amenity::getName).collect(Collectors.toList()) : 
                        Collections.emptyList());

        if (stats != null) {
            builder.avgPrice(stats.getAvgPrice())
                   .avgPricePerSqft(stats.getAvgPricePerSqft())
                   .rentalYield(stats.getRentalYield())
                   .vacancyRate(stats.getVacancyRate())
                   .roi(stats.getRoi());
        }

        if (aiSummary != null) {
            builder.aiSummary(aiSummary.getSummaryText())
                   .aiKeywords(aiSummary.getKeywords());
        }

        return builder.build();
    }
}
