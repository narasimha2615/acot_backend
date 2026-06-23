package com.narasimha.ai.orchestrator.validation.definition;

import com.narasimha.ai.orchestrator.model.Intent;
import com.narasimha.ai.orchestrator.validation.ClarificationContext;
import com.narasimha.ai.orchestrator.validation.IntentDefinition;
import com.narasimha.ai.transaction.dto.SearchFilters;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Intent definition for area-level analytics intents.
 * <p>
 * These intents provide meaningful results only when scoped to a specific community
 * or project. If neither is available from the merged conversation context and filters,
 * a single targeted clarification question is raised.
 * <p>
 * Supported intents: MARKET_ANALYSIS, PRICE_TREND, RENTAL_ANALYSIS, ROI_ANALYSIS
 */
@Component
public class AreaAnalyticsDefinition implements IntentDefinition {

    @Override
    public List<Intent> getSupportedIntents() {
        return List.of(
                Intent.MARKET_ANALYSIS,
                Intent.PRICE_TREND,
                Intent.RENTAL_ANALYSIS,
                Intent.ROI_ANALYSIS
        );
    }

    @Override
    public List<String> getMissingRequirements(ClarificationContext context) {
        List<String> questions = new ArrayList<>();
        SearchFilters filters = context.resolvedFilters();

        // Both community and project are absent — a location anchor is needed for analytics
        boolean hasCommunity = filters != null && filters.community() != null && !filters.community().isBlank();
        boolean hasProject = filters != null && filters.project() != null && !filters.project().isBlank();

        if (!hasCommunity && !hasProject) {
            questions.add(clarificationQuestion(context.intent()));
        }

        return questions;
    }

    /**
     * Returns the most natural clarification question for the given analytics intent.
     */
    private String clarificationQuestion(Intent intent) {
        return switch (intent) {
            case PRICE_TREND -> "Which community or project would you like to see price trends for?";
            case RENTAL_ANALYSIS -> "Which community or project should I analyze for rental trends?";
            case ROI_ANALYSIS -> "Which community or project would you like an ROI analysis for?";
            default -> "Which community or project would you like me to analyze?";
        };
    }
}
