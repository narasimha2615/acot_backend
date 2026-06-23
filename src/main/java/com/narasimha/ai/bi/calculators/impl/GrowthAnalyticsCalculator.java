package com.narasimha.ai.bi.calculators.impl;

import com.narasimha.ai.bi.calculators.AnalyticsCalculator;
import com.narasimha.ai.bi.dto.AnalyticsRequest;
import com.narasimha.ai.bi.dto.AnalyticsResult;
import com.narasimha.ai.bi.enums.AnalyticsType;
import com.narasimha.ai.bi.services.BIDataService;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;

@Component
public class GrowthAnalyticsCalculator implements AnalyticsCalculator {

    private final BIDataService dataService;

    public GrowthAnalyticsCalculator(BIDataService dataService) {
        this.dataService = dataService;
    }

    @Override
    public boolean supports(AnalyticsType type) {
        return type == AnalyticsType.GROWTH;
    }

    @Override
    public AnalyticsResult calculate(AnalyticsRequest request) {
        List<Object[]> yearly = dataService.getYearlyStats(request.filters());
        List<Object[]> quarterly = dataService.getQuarterlyStats(request.filters());
        List<Object[]> monthly = dataService.getMonthlyStats(request.filters());

        Map<String, Object> calculatedMetrics = new HashMap<>();
        Map<String, Object> supportingStats = new HashMap<>();

        // 1. Process Yearly & YoY Growth
        List<Map<String, Object>> yoyDetails = new ArrayList<>();
        double yearlyAppreciationPercent = 0.0;
        double cagr = 0.0;

        if (yearly != null && !yearly.isEmpty()) {
            double prevPrice = 0.0;
            for (Object[] row : yearly) {
                int year = ((Number) row[0]).intValue();
                double avgPrice = ((Number) row[1]).doubleValue();
                long count = ((Number) row[2]).longValue();
                double volume = ((Number) row[3]).doubleValue();

                double growth = 0.0;
                if (prevPrice > 0.0) {
                    growth = ((avgPrice - prevPrice) / prevPrice) * 100.0;
                }

                Map<String, Object> yrMap = new LinkedHashMap<>();
                yrMap.put("year", year);
                yrMap.put("averagePrice", avgPrice);
                yrMap.put("transactionCount", count);
                yrMap.put("salesVolume", volume);
                yrMap.put("yoyGrowthPercent", growth);
                yoyDetails.add(yrMap);

                if (prevPrice > 0.0) {
                    yearlyAppreciationPercent = growth; // last year's YoY
                }
                prevPrice = avgPrice;
            }

            // Calculate CAGR if >= 2 years
            if (yearly.size() >= 2) {
                double firstPrice = ((Number) yearly.get(0)[1]).doubleValue();
                double lastPrice = ((Number) yearly.get(yearly.size() - 1)[1]).doubleValue();
                int firstYear = ((Number) yearly.get(0)[0]).intValue();
                int lastYear = ((Number) yearly.get(yearly.size() - 1)[0]).intValue();

                int yearsDiff = lastYear - firstYear;
                if (yearsDiff > 0 && firstPrice > 0) {
                    cagr = (Math.pow((lastPrice / firstPrice), 1.0 / yearsDiff) - 1.0) * 100.0;
                }
            }
        }

        // 2. Process Monthly & MoM Growth
        List<Map<String, Object>> momDetails = new ArrayList<>();
        double monthlyAppreciationPercent = 0.0;
        if (monthly != null && !monthly.isEmpty()) {
            double prevPrice = 0.0;
            for (Object[] row : monthly) {
                int year = ((Number) row[0]).intValue();
                int month = ((Number) row[1]).intValue();
                double avgPrice = ((Number) row[2]).doubleValue();
                long count = ((Number) row[3]).longValue();

                double growth = 0.0;
                if (prevPrice > 0.0) {
                    growth = ((avgPrice - prevPrice) / prevPrice) * 100.0;
                }

                Map<String, Object> mthMap = new LinkedHashMap<>();
                mthMap.put("year", year);
                mthMap.put("month", month);
                mthMap.put("averagePrice", avgPrice);
                mthMap.put("transactionCount", count);
                mthMap.put("momGrowthPercent", growth);
                momDetails.add(mthMap);

                if (prevPrice > 0.0) {
                    monthlyAppreciationPercent = growth;
                }
                prevPrice = avgPrice;
            }
        }

        // 3. Process Quarterly & QoQ Growth
        List<Map<String, Object>> qoqDetails = new ArrayList<>();
        double quarterlyAppreciationPercent = 0.0;
        if (quarterly != null && !quarterly.isEmpty()) {
            double prevPrice = 0.0;
            for (Object[] row : quarterly) {
                int year = ((Number) row[0]).intValue();
                int quarter = ((Number) row[1]).intValue();
                double avgPrice = ((Number) row[2]).doubleValue();
                long count = ((Number) row[3]).longValue();

                double growth = 0.0;
                if (prevPrice > 0.0) {
                    growth = ((avgPrice - prevPrice) / prevPrice) * 100.0;
                }

                Map<String, Object> qtrMap = new LinkedHashMap<>();
                qtrMap.put("year", year);
                qtrMap.put("quarter", quarter);
                qtrMap.put("averagePrice", avgPrice);
                qtrMap.put("transactionCount", count);
                qtrMap.put("qoqGrowthPercent", growth);
                qoqDetails.add(qtrMap);

                if (prevPrice > 0.0) {
                    quarterlyAppreciationPercent = growth;
                }
                prevPrice = avgPrice;
            }
        }

        calculatedMetrics.put("yearlyAppreciationPercent", yearlyAppreciationPercent);
        calculatedMetrics.put("monthlyAppreciationPercent", monthlyAppreciationPercent);
        calculatedMetrics.put("quarterlyAppreciationPercent", quarterlyAppreciationPercent);
        calculatedMetrics.put("cagrPercent", cagr);
        calculatedMetrics.put("generalAppreciationPercent", yearlyAppreciationPercent != 0.0 ? yearlyAppreciationPercent : monthlyAppreciationPercent);

        supportingStats.put("yearlyGrowthSeries", yoyDetails);
        supportingStats.put("monthlyGrowthSeries", momDetails);
        supportingStats.put("quarterlyGrowthSeries", qoqDetails);

        return new AnalyticsResult(
                AnalyticsType.GROWTH,
                request.filters(),
                calculatedMetrics,
                supportingStats,
                1.0,
                LocalDateTime.now()
        );
    }
}
