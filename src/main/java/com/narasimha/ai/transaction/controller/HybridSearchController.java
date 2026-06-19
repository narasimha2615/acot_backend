package com.narasimha.ai.transaction.controller;

import com.narasimha.ai.transaction.dto.SearchResultDto;
import com.narasimha.ai.transaction.search.HybridSearchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * Controller for handling natural language hybrid search queries.
 */
@RestController
@RequestMapping("/api")
public class HybridSearchController {

    private final HybridSearchService searchService;

    /**
     * Constructs HybridSearchController.
     *
     * @param searchService the orchestrating search service
     */
    public HybridSearchController(HybridSearchService searchService) {
        this.searchService = searchService;
    }

    /**
     * GET /api/search?q=query — Executes the Hybrid AI Search Pipeline.
     * Runs off-thread on boundedElastic to prevent blocking netty threads.
     *
     * @param query natural language search query
     * @return search result summary with matching properties or analytics
     */
    @GetMapping("/search")
    public Mono<SearchResultDto> search(@RequestParam("q") String query) {
        return searchService.search(query)
                .subscribeOn(Schedulers.boundedElastic());
    }
}
