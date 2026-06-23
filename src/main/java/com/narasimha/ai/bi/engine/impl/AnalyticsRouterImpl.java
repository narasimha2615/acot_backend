package com.narasimha.ai.bi.engine.impl;

import com.narasimha.ai.bi.engine.AnalyticsRouter;
import com.narasimha.ai.bi.enums.AnalyticsType;
import com.narasimha.ai.orchestrator.model.Intent;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class AnalyticsRouterImpl implements AnalyticsRouter {

    @Override
    public Set<AnalyticsType> route(Intent intent, String query) {
        Set<AnalyticsType> types = new HashSet<>();
        if (intent == null) return types;

        switch (intent) {
            case MARKET_ANALYSIS:
                types.add(AnalyticsType.PRICE);
                types.add(AnalyticsType.TRANSACTION);
                types.add(AnalyticsType.GROWTH);
                types.add(AnalyticsType.DISTRIBUTION);
                break;
            case PRICE_TREND:
                types.add(AnalyticsType.PRICE);
                types.add(AnalyticsType.GROWTH);
                types.add(AnalyticsType.DISTRIBUTION);
                break;
            case RENTAL_ANALYSIS:
                types.add(AnalyticsType.YIELD);
                types.add(AnalyticsType.PRICE);
                break;
            case ROI_ANALYSIS:
                types.add(AnalyticsType.ROI);
                types.add(AnalyticsType.YIELD);
                break;
            case INVESTMENT_ADVICE:
                types.add(AnalyticsType.ROI);
                types.add(AnalyticsType.YIELD);
                types.add(AnalyticsType.GROWTH);
                break;
            case COMMUNITY_INFORMATION:
            case PROJECT_INFORMATION:
            case DEVELOPER_INFORMATION:
                types.add(AnalyticsType.RANKING);
                types.add(AnalyticsType.PRICE);
                types.add(AnalyticsType.DISTRIBUTION);
                break;
            case COMMUNITY_COMPARISON:
            case PROPERTY_COMPARISON:
            case DEVELOPER_COMPARISON:
            case MARKET_COMPARISON:
                types.add(AnalyticsType.PRICE);
                types.add(AnalyticsType.TRANSACTION);
                break;
            case PORTFOLIO_ANALYSIS:
                types.add(AnalyticsType.ROI);
                types.add(AnalyticsType.YIELD);
                types.add(AnalyticsType.PRICE);
                break;
            default:
                // Check query keywords as fallback
                if (query != null) {
                    String lower = query.toLowerCase();
                    if (lower.contains("price") || lower.contains("sqft") || lower.contains("psf")) {
                        types.add(AnalyticsType.PRICE);
                    }
                    if (lower.contains("growth") || lower.contains("appreciat")) {
                        types.add(AnalyticsType.GROWTH);
                    }
                    if (lower.contains("transaction") || lower.contains("sales") || lower.contains("volume")) {
                        types.add(AnalyticsType.TRANSACTION);
                    }
                    if (lower.contains("roi") || lower.contains("return")) {
                        types.add(AnalyticsType.ROI);
                    }
                    if (lower.contains("yield") || lower.contains("rent")) {
                        types.add(AnalyticsType.YIELD);
                    }
                    if (lower.contains("rank") || lower.contains("top") || lower.contains("best")) {
                        types.add(AnalyticsType.RANKING);
                    }
                    if (lower.contains("bedroom") || lower.contains("bed") || lower.contains("distribution")) {
                        types.add(AnalyticsType.DISTRIBUTION);
                    }
                }
                if (types.isEmpty()) {
                    types.add(AnalyticsType.PRICE); // default fallback
                }
                break;
        }

        return types;
    }
}
