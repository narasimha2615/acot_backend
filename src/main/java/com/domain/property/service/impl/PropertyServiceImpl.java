package com.domain.property.service.impl;

import com.domain.property.dto.PropertyDto;
import com.domain.property.entity.Property;
import com.domain.property.entity.PropertyAiSummary;
import com.domain.property.entity.PropertyStatistics;
import com.domain.property.mapper.PropertyMapper;
import com.domain.property.repository.PropertyAiSummaryRepository;
import com.domain.property.repository.PropertyRepository;
import com.domain.property.repository.PropertyStatisticsRepository;
import com.domain.property.service.PropertyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class PropertyServiceImpl implements PropertyService {

    private final PropertyRepository propertyRepository;
    private final PropertyStatisticsRepository statisticsRepository;
    private final PropertyAiSummaryRepository aiSummaryRepository;
    private final PropertyMapper propertyMapper;

    public PropertyServiceImpl(
            PropertyRepository propertyRepository,
            PropertyStatisticsRepository statisticsRepository,
            PropertyAiSummaryRepository aiSummaryRepository,
            PropertyMapper propertyMapper) {
        this.propertyRepository = propertyRepository;
        this.statisticsRepository = statisticsRepository;
        this.aiSummaryRepository = aiSummaryRepository;
        this.propertyMapper = propertyMapper;
    }

    @Override
    public PropertyDto getPropertyById(UUID id) {
        Property property = propertyRepository.findById(id).orElse(null);
        if (property == null) return null;
        PropertyStatistics stats = statisticsRepository.findByProperty_Id(id).orElse(null);
        PropertyAiSummary aiSummary = aiSummaryRepository.findByProperty_Id(id).orElse(null);
        return propertyMapper.toDto(property, stats, aiSummary);
    }

    @Override
    public List<PropertyDto> getAllProperties() {
        return propertyRepository.findAll().stream()
                .map(p -> {
                    PropertyStatistics stats = statisticsRepository.findByProperty_Id(p.getId()).orElse(null);
                    PropertyAiSummary aiSummary = aiSummaryRepository.findByProperty_Id(p.getId()).orElse(null);
                    return propertyMapper.toDto(p, stats, aiSummary);
                })
                .collect(Collectors.toList());
    }
}
