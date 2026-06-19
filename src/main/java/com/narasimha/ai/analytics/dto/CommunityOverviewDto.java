package com.narasimha.ai.analytics.dto;

public class CommunityOverviewDto {

    private String community;
    private Long transactionCount;
    private Double averagePrice;

    public CommunityOverviewDto() {
    }

    public CommunityOverviewDto(
            String community,
            Long transactionCount,
            Double averagePrice) {

        this.community = community;
        this.transactionCount = transactionCount;
        this.averagePrice = averagePrice;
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

    public Double getAveragePrice() {
        return averagePrice;
    }

    public void setAveragePrice(Double averagePrice) {
        this.averagePrice = averagePrice;
    }
}