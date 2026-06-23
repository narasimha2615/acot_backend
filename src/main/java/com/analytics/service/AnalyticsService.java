package com.analytics.service;

import com.analytics.dto.BedroomDistributionDto;
import com.analytics.dto.CommunityGrowthDto;
import com.analytics.dto.CommunityOverviewDto;
import com.analytics.dto.CommunityStatsDto;
import com.analytics.dto.MarketTrendDto;
import com.analytics.dto.PriceTrendDto;
import com.analytics.dto.ProjectStatsDto;
import com.analytics.dto.YearlyGrowthDto;

import java.util.List;

public interface AnalyticsService {

    List<CommunityStatsDto> getTopCommunities();
    
    Double getAveragePrice();
    
    CommunityOverviewDto getCommunityStats(String community);
    
    MarketTrendDto getMarketTrend();

    List<ProjectStatsDto> getTopProjects();

    List<BedroomDistributionDto> getBedroomDistribution();
    
    List<YearlyGrowthDto> getYearlyGrowth();
    
    List<PriceTrendDto> getPriceTrends();
    
    List<CommunityGrowthDto> getCommunityGrowth();

}