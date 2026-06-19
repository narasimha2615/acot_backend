package com.narasimha.ai.transaction.search;

import com.narasimha.ai.transaction.dto.ParsedQuery;

/**
 * Parser interface for natural language query intent and filter parsing.
 */
public interface QueryParser {
    
    /**
     * Parses the natural language question to extract structured intent, filters and search components.
     *
     * @param query raw natural language input
     * @return structured parsed query details
     */
    ParsedQuery parse(String query);
}
