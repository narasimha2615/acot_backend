package com.narasimha.ai.transaction.search;

import com.narasimha.ai.transaction.dto.ParsedQuery;
import com.narasimha.ai.transaction.dto.SearchResultDto;
import reactor.core.publisher.Mono;

/**
 * Interface representing a strategy for executing searches based on the query intent.
 */
public interface SearchStrategy {

    /**
     * Executes search operations matching the strategy intent.
     *
     * @param parsedQuery structured parsed query information
     * @return search result details wrapped in a reactive Mono
     */
    Mono<SearchResultDto> execute(ParsedQuery parsedQuery);

    /**
     * Checks if the strategy supports the given intent type.
     *
     * @param intent the intent string
     * @return true if supported, false otherwise
     */
    boolean supports(String intent);
}
