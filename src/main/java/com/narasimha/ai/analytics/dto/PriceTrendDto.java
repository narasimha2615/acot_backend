package com.narasimha.ai.analytics.dto;

public class PriceTrendDto {

    private Integer year;
    private Double averagePricePerSqft;

    public PriceTrendDto() {
    }

    public PriceTrendDto(
            Integer year,
            Double averagePricePerSqft) {

        this.year = year;
        this.averagePricePerSqft = averagePricePerSqft;
    }

    public Integer getYear() {
        return year;
    }

    public Double getAveragePricePerSqft() {
        return averagePricePerSqft;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public void setAveragePricePerSqft(
            Double averagePricePerSqft) {

        this.averagePricePerSqft =
                averagePricePerSqft;
    }
}