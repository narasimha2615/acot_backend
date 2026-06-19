package com.narasimha.ai.analytics.service;

import com.narasimha.ai.analytics.dto.BedroomDistributionDto;
import com.narasimha.ai.analytics.dto.CommunityGrowthDto;
import com.narasimha.ai.analytics.dto.CommunityOverviewDto;
import com.narasimha.ai.analytics.dto.CommunityStatsDto;
import com.narasimha.ai.analytics.dto.MarketTrendDto;
import com.narasimha.ai.analytics.dto.PriceTrendDto;
import com.narasimha.ai.analytics.dto.ProjectStatsDto;
import com.narasimha.ai.analytics.dto.YearlyGrowthDto;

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