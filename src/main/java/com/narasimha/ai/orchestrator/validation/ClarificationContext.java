package com.narasimha.ai.orchestrator.validation;

import com.narasimha.ai.chat.entity.ConversationContext;
import com.narasimha.ai.orchestrator.model.Intent;
import com.narasimha.ai.transaction.dto.SearchFilters;

/**
 * Immutable context record passed to the validation engine.
 * Bundles all information needed to make a clarification decision
 * without coupling the engine to the orchestrator internals.
 */
public record ClarificationContext(
        Intent intent,
        SearchFilters resolvedFilters,
        ConversationContext conversationCtx,
        double confidence
) {}
