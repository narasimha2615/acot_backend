package com.narasimha.ai.analytics.dto;

public class CommunityGrowthDto {

    private String community;
    private Double averagePrice;

    public CommunityGrowthDto() {
    }

    public CommunityGrowthDto(
            String community,
            Double averagePrice) {

        this.community = community;
        this.averagePrice = averagePrice;
    }

    public String getCommunity() {
        return community;
    }

    public Double getAveragePrice() {
        return averagePrice;
    }

    public void setCommunity(String community) {
        this.community = community;
    }

    public void setAveragePrice(
            Double averagePrice) {

        this.averagePrice = averagePrice;
    }
}