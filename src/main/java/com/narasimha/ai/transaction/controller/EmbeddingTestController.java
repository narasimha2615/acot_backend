package com.narasimha.ai.transaction.controller;

import com.narasimha.ai.transaction.embedding.GeminiEmbeddingClient;
import com.narasimha.ai.transaction.entity.TransactionEmbeddingEntity;
import com.narasimha.ai.transaction.service.SemanticSearchService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@RestController
@RequestMapping("/api/test")
public class EmbeddingTestController {

    private final GeminiEmbeddingClient client;
    private final SemanticSearchService searchService;

    public EmbeddingTestController(
            GeminiEmbeddingClient client,
            SemanticSearchService searchService) {

        this.client = client;
        this.searchService = searchService;
    }

    @GetMapping("/ping")
    public String ping() {
        return "pong";
    }

    @GetMapping("/embedding")
    public Mono<List<Double>> testEmbedding(
            @RequestParam String text) {
        return client.generateEmbedding(text)
                .doOnNext(vector -> System.out.println("Vector size: " + vector.size()));
    }

    @GetMapping("/search")
    public Mono<List<TransactionEmbeddingEntity>> search(
            @RequestParam("q") String query) {
        return Mono.fromCallable(() -> searchService.search(query))
                .subscribeOn(Schedulers.boundedElastic());
    }
}