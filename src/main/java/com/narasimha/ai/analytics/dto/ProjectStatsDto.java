package com.narasimha.ai.analytics.dto;

public class ProjectStatsDto {

    private String project;
    private Long transactionCount;

    public ProjectStatsDto() {
    }

    public ProjectStatsDto(
            String project,
            Long transactionCount) {

        this.project = project;
        this.transactionCount = transactionCount;
    }

    public String getProject() {
        return project;
    }

    public void setProject(String project) {
        this.project = project;
    }

    public Long getTransactionCount() {
        return transactionCount;
    }

    public void setTransactionCount(Long transactionCount) {
        this.transactionCount = transactionCount;
    }
}