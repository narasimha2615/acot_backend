package com.domain.project.service;

import com.domain.project.dto.ProjectDto;

import java.util.List;
import java.util.UUID;

public interface ProjectService {
    ProjectDto getProjectById(UUID id);
    List<ProjectDto> getAllProjects();
}
