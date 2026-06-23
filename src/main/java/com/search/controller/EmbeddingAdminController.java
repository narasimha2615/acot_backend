package com.search.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.embedding.service.EmbeddingService;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
@RequestMapping("/api/admin/embeddings")
public class EmbeddingAdminController {

    private final EmbeddingService embeddingService;

    public EmbeddingAdminController(
            EmbeddingService embeddingService) {

        this.embeddingService = embeddingService;
    }

    @PostMapping("/historical")
    public Mono<String> generateHistoricalEmbeddings() {

        return Mono.fromRunnable(
                embeddingService::generateMissingEmbeddings)
                .subscribeOn(Schedulers.boundedElastic())
                .thenReturn("Embeddings generated successfully");
    }
}