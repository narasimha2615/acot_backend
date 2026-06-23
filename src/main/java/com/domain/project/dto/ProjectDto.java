package com.domain.project.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectDto {
    private UUID id;
    private String projectName;
    private UUID communityId;
    private String communityName;
    private UUID developerId;
    private String developerName;
    private LocalDate launchDate;
    private LocalDate handoverDate;
    private String status;
    private Integer totalUnits;
    private Double latitude;
    private Double longitude;
}
