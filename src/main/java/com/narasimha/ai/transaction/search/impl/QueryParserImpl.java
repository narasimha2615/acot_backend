package com.narasimha.ai.transaction.search.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.narasimha.ai.transaction.dto.ParsedQuery;
import com.narasimha.ai.transaction.dto.SearchFilters;
import com.narasimha.ai.transaction.dto.SearchIntent;
import com.narasimha.ai.transaction.search.GeminiProvider;
import com.narasimha.ai.transaction.search.QueryParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implementation of QueryParser using GeminiProvider to parse questions.
 */
@Service
public class QueryParserImpl implements QueryParser {

    private static final Logger log = LoggerFactory.getLogger(QueryParserImpl.class);

    private final GeminiProvider geminiProvider;
    private final ObjectMapper objectMapper;

    public QueryParserImpl(GeminiProvider geminiProvider, ObjectMapper objectMapper) {
        this.geminiProvider = geminiProvider;
        this.objectMapper = objectMapper;
    }

    @Override
    public ParsedQuery parse(String query) {
        log.info("Parsing query: '{}'", query);

        String prompt = buildPrompt(query);
        String rawResponse = geminiProvider.generateContent(prompt);
        log.debug("Raw Gemini QueryParser response: {}", rawResponse);

        String cleanedJson = cleanJsonText(rawResponse);
        log.debug("Cleaned JSON: {}", cleanedJson);

        try {
            SearchIntent intent = objectMapper.readValue(cleanedJson, SearchIntent.class);
            log.info("Successfully parsed intent: {}, confidence: {}", intent.intent(), intent.confidence());

            // Build search filters
            String resolvedCommunity = intent.community() != null ? intent.community() : intent.location();
            SearchFilters filters = new SearchFilters(
                    intent.propertyType(),
                    intent.bedrooms(),
                    intent.bathrooms(),
                    resolvedCommunity,
                    intent.project(),
                    intent.developer(),
                    intent.minPrice(),
                    intent.maxPrice(),
                    intent.minArea(),
                    intent.maxArea(),
                    intent.completionStatus(),
                    intent.furnishing(),
                    intent.amenities(),
                    intent.keywords()
            );

            // Reconstruct comparison targets if intent is MARKET_INSIGHT/PRICE_TREND or custom keyword parsing
            List<String> comparisonTargets = new ArrayList<>();
            if (query.toLowerCase().contains("vs") || query.toLowerCase().contains("compare")) {
                if (intent.community() != null) comparisonTargets.add(intent.community());
                if (intent.location() != null && !intent.location().equalsIgnoreCase(intent.community())) {
                    comparisonTargets.add(intent.location());
                }
            }

            return new ParsedQuery(
                    query,
                    intent,
                    filters,
                    query, // semantic query maps to raw query for PGVector search
                    comparisonTargets
            );

        } catch (Exception e) {
            log.error("Failed to parse JSON response from Gemini Query Parser: {}", e.getMessage());
            throw new RuntimeException("Malformed search intent response: " + e.getMessage(), e);
        }
    }

    private String cleanJsonText(String raw) {
        if (raw == null) {
            return "{}";
        }
        String cleaned = raw.trim();
        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceAll("^```[a-zA-Z]*\\s*", "");
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.replaceAll("\\s*```$", "");
        }
        return cleaned.trim();
    }

    private String buildPrompt(String question) {
        return """
                You are an expert real estate query parser for Dubai Real Estate.

                Your job is to understand a user's natural language query and convert it into structured JSON.

                Return ONLY valid JSON.

                Do NOT return markdown.

                Do NOT wrap the JSON inside ```.

                Do NOT explain anything.

                If any value is missing, return null.

                Normalize values wherever possible.

                Recognize synonyms.

                Examples:

                Apartment = apartment, flat

                Villa = villa

                Townhouse = townhouse

                Penthouse = penthouse

                Office = office

                Warehouse = warehouse

                Land = land

                Property Types:
                APARTMENT
                VILLA
                TOWNHOUSE
                PENTHOUSE
                OFFICE
                WAREHOUSE
                LAND
                HOTEL
                BUILDING

                Transaction Types:
                BUY
                RENT

                Intent Types:
                PROPERTY_SEARCH
                MARKET_INSIGHT
                PRICE_TREND
                DEVELOPER_SEARCH
                PROJECT_SEARCH
                GENERAL_QUERY

                Return this JSON structure:

                {
                  "intent": "",
                  "propertyType": "",
                  "transactionType": "",
                  "location": "",
                  "community": "",
                  "subCommunity": "",
                  "developer": "",
                  "project": "",
                  "bedrooms": null,
                  "bathrooms": null,
                  "minPrice": null,
                  "maxPrice": null,
                  "currency": "AED",
                  "minArea": null,
                  "maxArea": null,
                  "areaUnit": "sqft",
                  "completionStatus": null,
                  "furnishing": null,
                  "amenities": [],
                  "keywords": [],
                  "confidence": 0.0
                }

                Now parse the following question:

                %s
                """.formatted(question);
    }
}
