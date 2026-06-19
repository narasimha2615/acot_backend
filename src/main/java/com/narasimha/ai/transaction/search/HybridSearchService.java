package com.narasimha.ai.transaction.search;

import com.narasimha.ai.transaction.dto.SearchResultDto;
import reactor.core.publisher.Mono;

/**
 * Orchestrator service for executing hybrid natural language search flows.
 */
public interface HybridSearchService {

    /**
     * Executes the hybrid search pipeline: parse question, execute strategy, synthesize answer response.
     *
     * @param query raw natural language input question
     * @return search result details containing answer, matches, and stats wrapped in a Mono
     */
    Mono<SearchResultDto> search(String query);
}
