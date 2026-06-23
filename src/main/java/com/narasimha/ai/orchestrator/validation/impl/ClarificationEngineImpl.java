package com.narasimha.ai.orchestrator.validation.impl;

import com.narasimha.ai.orchestrator.validation.ClarificationContext;
import com.narasimha.ai.orchestrator.validation.ClarificationEngine;
import com.narasimha.ai.orchestrator.validation.IntentDefinitionRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Intent-aware clarification engine implementation.
 * <p>
 * Delegates validation to the {@link IntentDefinitionRegistry} to determine
 * what information is genuinely missing from the merged conversation + query context.
 * <p>
 * Replaces the former static {@code checkClarification()} method inside AIOrchestratorImpl.
 */
@Service
public class ClarificationEngineImpl implements ClarificationEngine {

    private static final Logger log = LoggerFactory.getLogger(ClarificationEngineImpl.class);

    private final IntentDefinitionRegistry registry;

    /**
     * Constructs the engine with the intent definition registry.
     *
     * @param registry the intent definition registry
     */
    public ClarificationEngineImpl(IntentDefinitionRegistry registry) {
        this.registry = registry;
    }

    @Override
    public List<String> evaluate(ClarificationContext context) {
        log.debug("Evaluating clarification for intent: {}, filters: {}", context.intent(), context.resolvedFilters());
        List<String> questions = registry.resolve(context.intent()).getMissingRequirements(context);
        if (!questions.isEmpty()) {
            log.info("Clarification required for intent {}: {} question(s)", context.intent(), questions.size());
        }
        return questions;
    }

    @Override
    public String formatClarificationMessage(List<String> questions) {
        if (questions.isEmpty()) {
            return "";
        }
        if (questions.size() == 1) {
            return questions.get(0);
        }
        StringBuilder builder = new StringBuilder("To help you better, I have a couple of quick questions:\n");
        for (String q : questions) {
            builder.append("- ").append(q).append("\n");
        }
        return builder.toString().trim();
    }
}
