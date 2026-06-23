package com.orchestrator.validation;

import com.chat.entity.ConversationContext;
import com.orchestrator.model.Intent;
import com.search.dto.SearchFilters;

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
