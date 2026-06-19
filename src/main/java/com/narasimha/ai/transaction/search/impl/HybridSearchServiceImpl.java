package com.narasimha.ai.transaction.search.impl;

import com.narasimha.ai.transaction.dto.ParsedQuery;
import com.narasimha.ai.transaction.dto.SearchResultDto;
import com.narasimha.ai.transaction.search.AnswerGenerator;
import com.narasimha.ai.transaction.search.HybridSearchService;
import com.narasimha.ai.transaction.search.QueryParser;
import com.narasimha.ai.transaction.search.SearchStrategy;
import com.narasimha.ai.transaction.search.SearchStrategyRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

/**
 * Implementation of HybridSearchService orchestrating the search lifecycle.
 */
@Service
public class HybridSearchServiceImpl implements HybridSearchService {

    private static final Logger log = LoggerFactory.getLogger(HybridSearchServiceImpl.class);

    private final QueryParser queryParser;
    private final SearchStrategyRegistry strategyRegistry;
    private final AnswerGenerator answerGenerator;

    /**
     * Constructs HybridSearchServiceImpl.
     *
     * @param queryParser natural language query parser
     * @param strategyRegistry registry to route searches based on intent
     * @param answerGenerator synthesizes final responses
     */
    public HybridSearchServiceImpl(
            QueryParser queryParser,
            SearchStrategyRegistry strategyRegistry,
            AnswerGenerator answerGenerator) {
        this.queryParser = queryParser;
        this.strategyRegistry = strategyRegistry;
        this.answerGenerator = answerGenerator;
    }

    @Override
    public Mono<SearchResultDto> search(String query) {
        log.info("Processing search request for query: '{}'", query);

        return Mono.fromCallable(() -> queryParser.parse(query))
                .flatMap(parsedQuery -> {
                    String intent = parsedQuery.intent().intent();
                    SearchStrategy strategy = strategyRegistry.getStrategy(intent);
                    log.info("Routing query to strategy for intent: {}", intent);

                    return strategy.execute(parsedQuery)
                            .flatMap(rawResult -> {
                                // If strategy has already populated the answer (e.g. GeneralChat), return it directly
                                if (rawResult.answer() != null) {
                                    return Mono.just(rawResult);
                                }

                                // Otherwise, call AnswerGenerator to synthesize the summary
                                return answerGenerator.generateAnswer(parsedQuery, rawResult)
                                        .map(answer -> new SearchResultDto(
                                                answer,
                                                rawResult.results(),
                                                rawResult.matchedFilters(),
                                                rawResult.stats()
                                        ));
                            });
                })
                .doOnError(error -> log.error("Error occurred during hybrid search: {}", error.getMessage()));
    }
}
