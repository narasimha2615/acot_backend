package com.narasimha.ai.analytics.service.impl;

import com.narasimha.ai.analytics.dto.BedroomDistributionDto;
import com.narasimha.ai.analytics.dto.CommunityGrowthDto;
import com.narasimha.ai.analytics.dto.CommunityOverviewDto;
import com.narasimha.ai.analytics.dto.CommunityStatsDto;
import com.narasimha.ai.analytics.dto.MarketTrendDto;
import com.narasimha.ai.analytics.dto.PriceTrendDto;
import com.narasimha.ai.analytics.dto.ProjectStatsDto;
import com.narasimha.ai.analytics.dto.YearlyGrowthDto;
import com.narasimha.ai.transaction.repository.TransactionRepository;
import com.narasimha.ai.analytics.service.AnalyticsService;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnalyticsServiceImpl
        implements AnalyticsService {

    private final TransactionRepository repository;

    public AnalyticsServiceImpl(
            TransactionRepository repository) {

        this.repository = repository;
    }

    @Override
    public List<CommunityStatsDto> getTopCommunities() {

        return repository.getTopCommunities()
                .stream()
                .map(row -> new CommunityStatsDto(
                        (String) row[0],
                        (Long) row[1]
                ))
                .toList();
    }
    
    @Override
    public Double getAveragePrice() {

        return repository.getAveragePrice();
    }
    
    @Override
    public CommunityOverviewDto getCommunityStats(
            String community) {

        List<Object[]> result = repository.getCommunityStats(community);
        if (result.isEmpty()) {
            return new CommunityOverviewDto(community, 0L, 0.0);
        }

        Object[] row = result.get(0);

        return new CommunityOverviewDto(
                (String) row[0],
                (Long) row[1],
                ((Number) row[2]).doubleValue()
        );
    }
    
    @Override
    public MarketTrendDto getMarketTrend() {

        List<Object[]> result =
                repository.getMarketTrend();

        if (result.isEmpty()) {
            return new MarketTrendDto(
                    0L,
                    0.0,
                    0.0
            );
        }

        Object[] row = result.get(0);

        return new MarketTrendDto(
                ((Number) row[0]).longValue(),
                ((Number) row[1]).doubleValue(),
                ((Number) row[2]).doubleValue()
        );
    }
    
    @Override
    public List<ProjectStatsDto> getTopProjects() {

        return repository.getTopProjects()
                .stream()
                .map(row ->
                        new ProjectStatsDto(
                                (String) row[0],
                                ((Number) row[1]).longValue()
                        ))
                .toList();
    };
    
    @Override
    public List<BedroomDistributionDto>
    getBedroomDistribution() {

        return repository.getBedroomDistribution()
                .stream()
                .map(row ->
                        new BedroomDistributionDto(
                                ((Number) row[0]).intValue(),
                                ((Number) row[1]).longValue()
                        ))
                .toList();
    }
    
    
    @Override
    public List<YearlyGrowthDto> getYearlyGrowth() {

        return repository.getYearlyGrowth()
                .stream()
                .map(row -> new YearlyGrowthDto(
                        ((Number) row[0]).intValue(),
                        ((Number) row[1]).doubleValue()
                ))
                .toList();
    }
    
    @Override
    public List<PriceTrendDto> getPriceTrends() {

        return repository.getPriceTrends()
                .stream()
                .map(row -> new PriceTrendDto(
                        ((Number) row[0]).intValue(),
                        ((Number) row[1]).doubleValue()
                ))
                .toList();
    }
    
    @Override
    public List<CommunityGrowthDto>
    getCommunityGrowth() {

        return repository.getCommunityGrowth()
                .stream()
                .map(row -> new CommunityGrowthDto(
                        (String) row[0],
                        ((Number) row[1]).doubleValue()
                ))
                .toList();
    }
    
}