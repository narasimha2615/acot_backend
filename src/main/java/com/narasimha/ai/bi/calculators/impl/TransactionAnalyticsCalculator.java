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
public class TransactionAnalyticsCalculator implements AnalyticsCalculator {

    private final BIDataService dataService;

    public TransactionAnalyticsCalculator(BIDataService dataService) {
        this.dataService = dataService;
    }

    @Override
    public boolean supports(AnalyticsType type) {
        return type == AnalyticsType.TRANSACTION;
    }

    @Override
    public AnalyticsResult calculate(AnalyticsRequest request) {
        List<Object[]> yearly = dataService.getYearlyStats(request.filters());
        List<Object[]> quarterly = dataService.getQuarterlyStats(request.filters());
        List<Object[]> monthly = dataService.getMonthlyStats(request.filters());

        Map<String, Object> calculatedMetrics = new HashMap<>();
        Map<String, Object> supportingStats = new HashMap<>();

        long totalCount = 0;
        double totalVolume = 0.0;

        List<Map<String, Object>> yearlySeries = new ArrayList<>();
        if (yearly != null) {
            for (Object[] row : yearly) {
                int year = ((Number) row[0]).intValue();
                double avgPrice = ((Number) row[1]).doubleValue();
                long count = ((Number) row[2]).longValue();
                double volume = ((Number) row[3]).doubleValue();

                totalCount += count;
                totalVolume += volume;

                Map<String, Object> yr = new LinkedHashMap<>();
                yr.put("year", year);
                yr.put("transactionCount", count);
                yr.put("salesVolume", volume);
                yr.put("averagePrice", avgPrice);
                yearlySeries.add(yr);
            }
        }

        List<Map<String, Object>> quarterlySeries = new ArrayList<>();
        if (quarterly != null) {
            for (Object[] row : quarterly) {
                int year = ((Number) row[0]).intValue();
                int quarter = ((Number) row[1]).intValue();
                double avgPrice = ((Number) row[2]).doubleValue();
                long count = ((Number) row[3]).longValue();
                double volume = ((Number) row[4]).doubleValue();

                Map<String, Object> qtr = new LinkedHashMap<>();
                qtr.put("year", year);
                qtr.put("quarter", quarter);
                qtr.put("transactionCount", count);
                qtr.put("salesVolume", volume);
                qtr.put("averagePrice", avgPrice);
                quarterlySeries.add(qtr);
            }
        }

        List<Map<String, Object>> monthlySeries = new ArrayList<>();
        if (monthly != null) {
            for (Object[] row : monthly) {
                int year = ((Number) row[0]).intValue();
                int month = ((Number) row[1]).intValue();
                double avgPrice = ((Number) row[2]).doubleValue();
                long count = ((Number) row[3]).longValue();
                double volume = ((Number) row[4]).doubleValue();

                Map<String, Object> mth = new LinkedHashMap<>();
                mth.put("year", year);
                mth.put("month", month);
                mth.put("transactionCount", count);
                mth.put("salesVolume", volume);
                mth.put("averagePrice", avgPrice);
                monthlySeries.add(mth);
            }
        }

        calculatedMetrics.put("transactionCount", totalCount);
        calculatedMetrics.put("salesVolume", totalVolume);

        supportingStats.put("yearlyVolumeSeries", yearlySeries);
        supportingStats.put("quarterlyVolumeSeries", quarterlySeries);
        supportingStats.put("monthlyVolumeSeries", monthlySeries);

        return new AnalyticsResult(
                AnalyticsType.TRANSACTION,
                request.filters(),
                calculatedMetrics,
                supportingStats,
                1.0,
                LocalDateTime.now()
        );
    }
}
