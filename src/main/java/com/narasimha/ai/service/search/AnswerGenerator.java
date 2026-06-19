package com.narasimha.ai.service.search;

import com.narasimha.ai.dto.ParsedQuery;
import com.narasimha.ai.dto.SearchResultDto;
import reactor.core.publisher.Mono;

/**
 * Service to generate natural language answers from search results.
 */
public interface AnswerGenerator {

    /**
     * Synthesizes conversational answer summary using query and query results.
     *
     * @param parsedQuery structured query representation
     * @param rawResults preliminary search results with matches or stats
     * @return generated answer string wrapped in a Mono
     */
    Mono<String> generateAnswer(ParsedQuery parsedQuery, SearchResultDto rawResults);
}
