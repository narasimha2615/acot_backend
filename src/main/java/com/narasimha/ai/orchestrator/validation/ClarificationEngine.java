package com.narasimha.ai.orchestrator.validation;

import java.util.List;

/**
 * Central entry point for the intent-aware clarification engine.
 * <p>
 * Given the full resolution context, evaluates whether the system has
 * sufficient information to execute the user's request, or whether
 * targeted clarification questions should be returned to the user.
 */
public interface ClarificationEngine {

    /**
     * Evaluates the context and returns any missing requirements.
     *
     * @param context the clarification context including intent, merged filters, and conversation state
     * @return empty list if execution can proceed; non-empty list of clarification questions if needed
     */
    List<String> evaluate(ClarificationContext context);

    /**
     * Formats a list of clarification questions into a conversational assistant message.
     *
     * @param questions the list of clarification questions to format
     * @return formatted assistant clarification prompt string
     */
    String formatClarificationMessage(List<String> questions);
}
