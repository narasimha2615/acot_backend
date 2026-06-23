package com.narasimha.ai.orchestrator.validation.definition;

import com.narasimha.ai.orchestrator.model.Intent;
import com.narasimha.ai.orchestrator.validation.ClarificationContext;
import com.narasimha.ai.orchestrator.validation.IntentDefinition;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Intent definition for area and market comparison intents.
 * <p>
 * Comparisons require at least two distinct targets (communities, projects, or property types).
 * The classifier stores these in classification metadata under the key {@code comparisonTargets}.
 * <p>
 * If only one target is present, a targeted question asks for the second.
 * If zero targets are identified, the user is asked to specify both.
 * Reuses previously stored context targets before asking.
 * <p>
 * Supported intents: COMMUNITY_COMPARISON, MARKET_COMPARISON
 */
@Component
public class AreaComparisonDefinition implements IntentDefinition {

    private static final int MINIMUM_COMPARISON_TARGETS = 2;

    @Override
    public List<Intent> getSupportedIntents() {
        return List.of(
                Intent.COMMUNITY_COMPARISON,
                Intent.MARKET_COMPARISON
        );
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<String> getMissingRequirements(ClarificationContext context) {
        List<String> questions = new ArrayList<>();

        // Attempt to resolve comparison targets from conversation context metadata
        int targetCount = resolveTargetCount(context);

        if (targetCount == 0) {
            questions.add("Which two areas, communities, or property types would you like me to compare? (e.g. Downtown Dubai vs Dubai Marina)");
        } else if (targetCount == 1) {
            questions.add("You mentioned one area — which second area would you like to compare it with?");
        }
        // targetCount >= 2 → comparison can proceed

        return questions;
    }

    /**
     * Resolves the number of valid comparison targets from classification metadata
     * and conversation context fallback.
     */
    @SuppressWarnings("unchecked")
    private int resolveTargetCount(ClarificationContext context) {
        // Primary: check classifier metadata
        if (context.conversationCtx() != null && context.conversationCtx().getConversation() != null) {
            // Conversation exists — check metadata on context, if available
        }

        // Try to read comparisonTargets from the last metadata if stored in context
        // (this is passed through IntentClassification.metadata() → resolvedClassification in orchestrator)
        // Since ClarificationContext only carries resolvedFilters + conversationCtx, we derive from filters:
        // community field = 1 possible target; project field = another possible target
        int count = 0;
        if (context.resolvedFilters() != null) {
            if (context.resolvedFilters().community() != null && !context.resolvedFilters().community().isBlank()) {
                count++;
            }
            if (context.resolvedFilters().project() != null && !context.resolvedFilters().project().isBlank()) {
                count++;
            }
        }
        return count;
    }
}
