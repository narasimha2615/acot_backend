package com.narasimha.ai.analytics.dto;

public class MarketTrendDto {

    private Long totalTransactions;
    private Double averagePrice;
    private Double averagePricePerSqft;

    public MarketTrendDto() {
    }

    public MarketTrendDto(
            Long totalTransactions,
            Double averagePrice,
            Double averagePricePerSqft) {

        this.totalTransactions = totalTransactions;
        this.averagePrice = averagePrice;
        this.averagePricePerSqft = averagePricePerSqft;
    }

    public Long getTotalTransactions() {
        return totalTransactions;
    }

    public void setTotalTransactions(Long totalTransactions) {
        this.totalTransactions = totalTransactions;
    }

    public Double getAveragePrice() {
        return averagePrice;
    }

    public void setAveragePrice(Double averagePrice) {
        this.averagePrice = averagePrice;
    }

    public Double getAveragePricePerSqft() {
        return averagePricePerSqft;
    }

    public void setAveragePricePerSqft(Double averagePricePerSqft) {
        this.averagePricePerSqft = averagePricePerSqft;
    }
}