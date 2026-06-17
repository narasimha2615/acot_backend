package com.narasimha.ai.service;

import com.narasimha.ai.dto.BedroomDistributionDto;
import com.narasimha.ai.dto.CommunityGrowthDto;
import com.narasimha.ai.dto.CommunityOverviewDto;
import com.narasimha.ai.dto.CommunityStatsDto;
import com.narasimha.ai.dto.MarketTrendDto;
import com.narasimha.ai.dto.PriceTrendDto;
import com.narasimha.ai.dto.ProjectStatsDto;
import com.narasimha.ai.dto.YearlyGrowthDto;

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