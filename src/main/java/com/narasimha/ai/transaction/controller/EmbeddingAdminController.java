package com.narasimha.ai.transaction.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.narasimha.ai.transaction.service.EmbeddingService;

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
                embeddingService::generateHistoricalEmbeddings)
                .subscribeOn(Schedulers.boundedElastic())
                .thenReturn("Historical embeddings generated successfully");
    }
}