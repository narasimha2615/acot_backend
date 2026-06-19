package com.narasimha.ai.analytics.dto;

public class BedroomDistributionDto {

    private Integer bedrooms;
    private Long count;

    public BedroomDistributionDto() {
    }

    public BedroomDistributionDto(
            Integer bedrooms,
            Long count) {

        this.bedrooms = bedrooms;
        this.count = count;
    }

    public Integer getBedrooms() {
        return bedrooms;
    }

    public void setBedrooms(Integer bedrooms) {
        this.bedrooms = bedrooms;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }
}