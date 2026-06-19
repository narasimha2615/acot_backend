package com.narasimha.ai.analytics.dto;

public class YearlyGrowthDto {

    private Integer year;
    private Double averagePrice;

    public YearlyGrowthDto() {
    }

    public YearlyGrowthDto(
            Integer year,
            Double averagePrice) {

        this.year = year;
        this.averagePrice = averagePrice;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public Double getAveragePrice() {
        return averagePrice;
    }

    public void setAveragePrice(Double averagePrice) {
        this.averagePrice = averagePrice;
    }
}