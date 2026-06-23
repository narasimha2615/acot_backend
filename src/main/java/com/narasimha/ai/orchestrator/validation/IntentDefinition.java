package com.narasimha.ai.orchestrator.validation;

import com.narasimha.ai.orchestrator.model.Intent;

import java.util.List;

/**
 * Defines the validation contract for a specific set of intents.
 * <p>
 * Each implementation declares:
 * <ul>
 *   <li>Which intents it covers via {@link #getSupportedIntents()}</li>
 *   <li>What is missing for those intents via {@link #getMissingRequirements(ClarificationContext)}</li>
 * </ul>
 * Adding support for a new intent only requires creating a new implementation —
 * no changes to the registry or orchestrator are necessary.
 */
public interface IntentDefinition {

    /**
     * Returns the list of intents this definition handles.
     *
     * @return supported intents
     */
    List<Intent> getSupportedIntents();

    /**
     * Evaluates the given context and returns a list of clarification questions
     * for any genuinely missing required information.
     * <p>
     * The context already contains merged filters (conversation + current query),
     * so implementations must never ask for information already present in the merged state.
     *
     * @param context the fully resolved clarification context
     * @return empty list if execution can proceed; non-empty list of questions if clarification is needed
     */
    List<String> getMissingRequirements(ClarificationContext context);
}
