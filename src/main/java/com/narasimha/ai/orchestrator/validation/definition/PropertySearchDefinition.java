package com.narasimha.ai.orchestrator.validation.definition;

import com.narasimha.ai.orchestrator.model.Intent;
import com.narasimha.ai.orchestrator.validation.ClarificationContext;
import com.narasimha.ai.orchestrator.validation.IntentDefinition;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Intent definition for property search and recommendation intents.
 * <p>
 * Deliberately requires NO minimum fields. A user asking "Show me apartments"
 * should receive results for all of Dubai — never be blocked by mandatory fields.
 * <p>
 * Supported intents: PROPERTY_SEARCH, PROPERTY_RECOMMENDATION, SIMILAR_PROPERTIES
 */
@Component
public class PropertySearchDefinition implements IntentDefinition {

    @Override
    public List<Intent> getSupportedIntents() {
        return List.of(
                Intent.PROPERTY_SEARCH,
                Intent.PROPERTY_RECOMMENDATION,
                Intent.SIMILAR_PROPERTIES
        );
    }

    @Override
    public List<String> getMissingRequirements(ClarificationContext context) {
        // No mandatory fields for property search.
        // The search engine applies whatever filters are available and returns all Dubai if none specified.
        return Collections.emptyList();
    }
}
