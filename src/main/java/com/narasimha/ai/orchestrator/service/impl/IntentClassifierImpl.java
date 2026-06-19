package com.narasimha.ai.orchestrator.service.impl;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.narasimha.ai.transaction.dto.SearchFilters;
import com.narasimha.ai.orchestrator.model.Intent;
import com.narasimha.ai.orchestrator.model.IntentClassification;
import com.narasimha.ai.orchestrator.service.IntentClassifier;
import com.narasimha.ai.orchestrator.service.LLMService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.HashMap;

/**
 * Implementation of IntentClassifier using Gemini structured output.
 */
@Service
public class IntentClassifierImpl implements IntentClassifier {

    private static final Logger log = LoggerFactory.getLogger(IntentClassifierImpl.class);

    private final LLMService llmService;

    /**
     * Constructs IntentClassifierImpl.
     *
     * @param llmService LLM integration service
     */
    public IntentClassifierImpl(LLMService llmService) {
        this.llmService = llmService;
    }

    @Override
    public Mono<IntentClassification> classify(String query) {
        log.info("Classifying query: '{}'", query);

        String prompt = buildPrompt(query);

        return llmService.generateStructured(prompt, RawClassification.class)
                .map(raw -> {
                    Intent intent;
                    try {
                        intent = Intent.valueOf(raw.intent().toUpperCase().trim());
                    } catch (Exception e) {
                        log.warn("Unknown intent returned from LLM: '{}'. Defaulting to UNKNOWN.", raw.intent());
                        intent = Intent.UNKNOWN;
                    }

                    Double confidence = raw.confidence() != null ? raw.confidence() : 1.0;
                    SearchFilters filters = raw.filters();
                    if (filters == null) {
                        filters = new SearchFilters(null, null, null, null, null, null, null, null, null, null, null, null, Collections.emptyList(), Collections.emptyList());
                    }

                    java.util.Map<String, Object> metadata = raw.metadata();
                    if (metadata == null) {
                        metadata = new java.util.HashMap<>();
                    }

                    return new IntentClassification(intent, confidence, filters, metadata);
                })
                .onErrorResume(error -> {
                    log.error("Failed to classify query: {}. Falling back to GENERAL_REAL_ESTATE_CHAT.", error.getMessage());
                    SearchFilters emptyFilters = new SearchFilters(null, null, null, null, null, null, null, null, null, null, null, null, Collections.emptyList(), Collections.emptyList());
                    return Mono.just(new IntentClassification(Intent.GENERAL_REAL_ESTATE_CHAT, 1.0, emptyFilters, new HashMap<>()));
                });
    }

    private String buildPrompt(String question) {
        return """
                You are the core AI Intent Classifier for STRATA, a Dubai Real Estate platform.
                Your job is to read the user's natural language query, match it to one of the 29 supported intents, and extract any search filters (bedrooms, price limits, community, project, developer, property type, area, etc.).

                Supported Intents:
                - PROPERTY_SEARCH: General search for listings matching query criteria.
                - PROPERTY_RECOMMENDATION: Asking for properties to buy/rent that fit dynamic preferences.
                - SIMILAR_PROPERTIES: Asking for properties similar to a specific project or reference.
                - MARKET_ANALYSIS: Queries about general transaction volume, average prices, market indices.
                - PRICE_TREND: Specific historical price movement, time-series projections.
                - RENTAL_ANALYSIS: Queries targeting rental yield, average rents, tenancy statistics.
                - ROI_ANALYSIS: Queries targeting return on investment, net/gross yields.
                - INVESTMENT_ADVICE: General advice on whether to buy, where to invest, market timing.
                - COMMUNITY_INFORMATION: Informative lookup of community details, local features.
                - PROJECT_INFORMATION: Information on specific construction projects/towers.
                - DEVELOPER_INFORMATION: Information on real estate developers (Emaar, Nakheel, DAMAC).
                - PROPERTY_COMPARISON: Comparing multiple specific listings/properties.
                - COMMUNITY_COMPARISON: Comparing statistics/features of multiple communities (e.g. Marina vs Downtown).
                - DEVELOPER_COMPARISON: Comparing developers.
                - MARKET_COMPARISON: General comparison of markets.
                - GENERAL_REAL_ESTATE_CHAT: General conversational queries about real estate.
                - RAG_DOCUMENT_SEARCH: Searching document policies, regulations.
                - FAQ: Frequently asked platform/general questions.
                - NEWS_SEARCH: Inquiring about recent real estate news/updates.
                - LEGAL_INFORMATION: General legal guidelines or dispute regulations.
                - EJARI_INFORMATION: Questions regarding Ejari contracts, registration, termination.
                - OQOOD_INFORMATION: Questions regarding Oqood (off-plan registration).
                - DLD_INFORMATION: Questions regarding Dubai Land Department rules, transfer fees.
                - MORTGAGE_INFORMATION: Queries on mortgages, rates, eligibility in Dubai.
                - OFFPLAN_INFORMATION: Queries about off-plan launches, payment plans.
                - READY_PROPERTY_INFORMATION: Queries on ready secondary market properties.
                - PORTFOLIO_ANALYSIS: Portfolio metrics, tracking investments.
                - CUSTOMER_ASSISTANT: General support assistance.
                - UNKNOWN: Fallback for unclassified questions.

                Return ONLY a valid JSON object matching the following structure:
                {
                  "intent": "INTENT_NAME",
                  "confidence": 0.95,
                  "filters": {
                    "propertyType": "APARTMENT/VILLA/TOWNHOUSE/PENTHOUSE/OFFICE/WAREHOUSE/LAND/HOTEL/BUILDING or null",
                    "bedrooms": null,
                    "bathrooms": null,
                    "community": "Community name string or null",
                    "project": "Project name string or null",
                    "developer": "Developer name string or null",
                    "minPrice": null,
                    "maxPrice": null,
                    "minArea": null,
                    "maxArea": null,
                    "completionStatus": "READY/OFF_PLAN or null",
                    "furnishing": "FURNISHED/UNFURNISHED or null",
                    "amenities": [],
                    "keywords": []
                  },
                  "metadata": {
                    "comparisonType": "COMMUNITY/PROJECT/PROPERTY_TYPE/DEVELOPER/GENERAL or null (use ONLY for comparison intents)",
                    "comparisonTargets": ["Target A", "Target B" or null (use ONLY for comparison intents)]
                  }
                }

                Do NOT wrap the JSON inside markdown code blocks. Do NOT explain anything.

                Now classify the following question:
                %s
                """.formatted(question);
    }

    /**
     * DTO for raw JSON mapping from LLM.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static record RawClassification(
            String intent,
            Double confidence,
            SearchFilters filters,
            java.util.Map<String, Object> metadata
    ) {}
}
