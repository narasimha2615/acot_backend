package com.domain.project.mapper;

import com.domain.project.dto.ProjectDto;
import com.domain.project.entity.Project;
import org.springframework.stereotype.Component;

@Component
public class ProjectMapper {

    public ProjectDto toDto(Project entity) {
        if (entity == null) return null;
        return ProjectDto.builder()
                .id(entity.getId())
                .projectName(entity.getProjectName())
                .communityId(entity.getCommunity() != null ? entity.getCommunity().getId() : null)
                .communityName(entity.getCommunity() != null ? entity.getCommunity().getName() : null)
                .developerId(entity.getDeveloper() != null ? entity.getDeveloper().getId() : null)
                .developerName(entity.getDeveloper() != null ? entity.getDeveloper().getName() : null)
                .launchDate(entity.getLaunchDate())
                .handoverDate(entity.getHandoverDate())
                .status(entity.getStatus())
                .totalUnits(entity.getTotalUnits())
                .latitude(entity.getLatitude())
                .longitude(entity.getLongitude())
                .build();
    }
}
