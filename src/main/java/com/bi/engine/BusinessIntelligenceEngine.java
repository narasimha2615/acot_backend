package com.bi.engine;

import com.bi.dto.AnalyticsRequest;
import com.bi.dto.AnalyticsResult;

import java.util.List;

/**
 * Core interface for the STRATA Business Intelligence (BI) Engine.
 */
public interface BusinessIntelligenceEngine {
    /**
     * Executes analytical calculations based on the request and returns structured results.
     */
    List<AnalyticsResult> execute(AnalyticsRequest request);
}
