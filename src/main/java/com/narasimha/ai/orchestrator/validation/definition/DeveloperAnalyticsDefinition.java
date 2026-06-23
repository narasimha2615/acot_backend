package com.narasimha.ai.orchestrator.validation.definition;

import com.narasimha.ai.orchestrator.model.Intent;
import com.narasimha.ai.orchestrator.validation.ClarificationContext;
import com.narasimha.ai.orchestrator.validation.IntentDefinition;
import com.narasimha.ai.transaction.dto.SearchFilters;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Intent definition for developer-specific lookup and comparison intents.
 * <p>
 * Meaningful developer analytics require knowing which developer to look up.
 * If the developer name is absent from the merged context and filters, a single
 * clarification question is raised.
 * <p>
 * Supported intents: DEVELOPER_INFORMATION, DEVELOPER_COMPARISON
 */
@Component
public class DeveloperAnalyticsDefinition implements IntentDefinition {

    @Override
    public List<Intent> getSupportedIntents() {
        return List.of(
                Intent.DEVELOPER_INFORMATION,
                Intent.DEVELOPER_COMPARISON
        );
    }

    @Override
    public List<String> getMissingRequirements(ClarificationContext context) {
        List<String> questions = new ArrayList<>();
        SearchFilters filters = context.resolvedFilters();

        boolean hasDeveloper = filters != null && filters.developer() != null && !filters.developer().isBlank();

        if (!hasDeveloper) {
            questions.add(clarificationQuestion(context.intent()));
        }

        return questions;
    }

    private String clarificationQuestion(Intent intent) {
        if (intent == Intent.DEVELOPER_COMPARISON) {
            return "Which developer(s) would you like me to compare? (e.g. Emaar, DAMAC, Nakheel)";
        }
        return "Which developer would you like to know more about? (e.g. Emaar, DAMAC, Nakheel)";
    }
}
