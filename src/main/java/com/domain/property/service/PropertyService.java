package com.domain.property.service;

import com.domain.property.dto.PropertyDto;

import java.util.List;
import java.util.UUID;

public interface PropertyService {
    PropertyDto getPropertyById(UUID id);
    List<PropertyDto> getAllProperties();
}
