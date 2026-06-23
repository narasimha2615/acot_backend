package com.bi.engine;

import com.bi.enums.AnalyticsType;
import com.orchestrator.model.Intent;

import java.util.Set;

/**
 * Interface responsible for mapping orchestration intent/query inputs to BI engine analytical types.
 */
public interface AnalyticsRouter {
    /**
     * Resolves the target set of AnalyticsTypes based on the user intent and query text.
     */
    Set<AnalyticsType> route(Intent intent, String query);
}
