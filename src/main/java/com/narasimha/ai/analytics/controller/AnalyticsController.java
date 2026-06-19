package com.narasimha.ai.analytics.controller;

import com.narasimha.ai.analytics.dto.BedroomDistributionDto;
import com.narasimha.ai.analytics.dto.CommunityGrowthDto;
import com.narasimha.ai.analytics.dto.CommunityOverviewDto;
import com.narasimha.ai.analytics.dto.CommunityStatsDto;
import com.narasimha.ai.analytics.dto.MarketTrendDto;
import com.narasimha.ai.analytics.dto.PriceTrendDto;
import com.narasimha.ai.analytics.dto.ProjectStatsDto;
import com.narasimha.ai.analytics.dto.YearlyGrowthDto;
import com.narasimha.ai.analytics.service.AnalyticsService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin("*")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(
            AnalyticsService analyticsService) {

        this.analyticsService = analyticsService;
    }

    @GetMapping("/top-communities")
    public List<CommunityStatsDto> getTopCommunities() {

        return analyticsService.getTopCommunities();
    }
    
    @GetMapping("/average-price")
    public Double getAveragePrice() {

        return analyticsService.getAveragePrice();
    }
    
    @GetMapping("/community-stats")
    public CommunityOverviewDto getCommunityStats(

            @RequestParam String community) {

        return analyticsService.getCommunityStats(
                community
        );
    }
    
    @GetMapping("/market-trends")
    public MarketTrendDto marketTrends() {

        return analyticsService.getMarketTrend();
    }
    
    @GetMapping("/top-projects")
    public List<ProjectStatsDto> topProjects() {

        return analyticsService.getTopProjects();
    }
    
    @GetMapping("/bedroom-distribution")
    public List<BedroomDistributionDto>
    bedroomDistribution() {

        return analyticsService
                .getBedroomDistribution();
    }
    
    @GetMapping("/yearly-growth")
    public List<YearlyGrowthDto> yearlyGrowth() {

        return analyticsService.getYearlyGrowth();
    }
    
    @GetMapping("/price-trends")
    public List<PriceTrendDto> priceTrends() {

        return analyticsService.getPriceTrends();
    }
    
    @GetMapping("/community-growth")
    public List<CommunityGrowthDto>
    communityGrowth() {

        return analyticsService
                .getCommunityGrowth();
    }
}