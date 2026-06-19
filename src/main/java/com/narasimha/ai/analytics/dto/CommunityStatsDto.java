package com.narasimha.ai.analytics.dto;

public class CommunityStatsDto {

    private String community;
    private Long transactionCount;

    public CommunityStatsDto() {
    }

    public CommunityStatsDto(
            String community,
            Long transactionCount) {

        this.community = community;
        this.transactionCount = transactionCount;
    }

    public String getCommunity() {
        return community;
    }

    public void setCommunity(String community) {
        this.community = community;
    }

    public Long getTransactionCount() {
        return transactionCount;
    }

    public void setTransactionCount(Long transactionCount) {
        this.transactionCount = transactionCount;
    }
}