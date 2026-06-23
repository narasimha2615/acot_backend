package com.narasimha.ai.orchestrator.validation.definition;

import com.narasimha.ai.orchestrator.model.Intent;
import com.narasimha.ai.orchestrator.validation.ClarificationContext;
import com.narasimha.ai.orchestrator.validation.IntentDefinition;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Catch-all intent definition for intents that require no minimum information to execute.
 * <p>
 * These intents either work on general knowledge, handle open-ended conversational chat,
 * or rely on RAG/document search without requiring specific filter values.
 * <p>
 * This definition is also the registry fallback for any intent not explicitly covered
 * by another {@link IntentDefinition} implementation.
 * <p>
 * Supported intents:
 * GENERAL_REAL_ESTATE_CHAT, RAG_DOCUMENT_SEARCH, FAQ, INVESTMENT_ADVICE,
 * CUSTOMER_ASSISTANT, LEGAL_INFORMATION, EJARI_INFORMATION, OQOOD_INFORMATION,
 * DLD_INFORMATION, MORTGAGE_INFORMATION, OFFPLAN_INFORMATION, READY_PROPERTY_INFORMATION,
 * PORTFOLIO_ANALYSIS, NEWS_SEARCH, UNKNOWN
 */
@Component
public class NoRequirementsDefinition implements IntentDefinition {

    @Override
    public List<Intent> getSupportedIntents() {
        return List.of(
                Intent.GENERAL_REAL_ESTATE_CHAT,
                Intent.RAG_DOCUMENT_SEARCH,
                Intent.FAQ,
                Intent.INVESTMENT_ADVICE,
                Intent.CUSTOMER_ASSISTANT,
                Intent.LEGAL_INFORMATION,
                Intent.EJARI_INFORMATION,
                Intent.OQOOD_INFORMATION,
                Intent.DLD_INFORMATION,
                Intent.MORTGAGE_INFORMATION,
                Intent.OFFPLAN_INFORMATION,
                Intent.READY_PROPERTY_INFORMATION,
                Intent.PORTFOLIO_ANALYSIS,
                Intent.NEWS_SEARCH,
                Intent.COMMUNITY_INFORMATION,
                Intent.UNKNOWN
        );
    }

    @Override
    public List<String> getMissingRequirements(ClarificationContext context) {
        // No requirements — always execute immediately
        return Collections.emptyList();
    }
}
