package com.narasimha.ai.orchestrator.validation.definition;

import com.narasimha.ai.orchestrator.model.Intent;
import com.narasimha.ai.orchestrator.validation.ClarificationContext;
import com.narasimha.ai.orchestrator.validation.IntentDefinition;
import com.narasimha.ai.transaction.dto.SearchFilters;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Intent definition for project-specific lookup intents.
 * <p>
 * Specific project information can only be fetched when the project name is known.
 * If absent from the merged context and filters, a clarification question is raised.
 * <p>
 * Supported intents: PROJECT_INFORMATION
 */
@Component
public class ProjectAnalyticsDefinition implements IntentDefinition {

    @Override
    public List<Intent> getSupportedIntents() {
        return List.of(Intent.PROJECT_INFORMATION);
    }

    @Override
    public List<String> getMissingRequirements(ClarificationContext context) {
        List<String> questions = new ArrayList<>();
        SearchFilters filters = context.resolvedFilters();

        boolean hasProject = filters != null && filters.project() != null && !filters.project().isBlank();

        if (!hasProject) {
            questions.add("Which project would you like information about? (e.g. Burj Khalifa, Marina Gate, Bluewaters)");
        }

        return questions;
    }
}
