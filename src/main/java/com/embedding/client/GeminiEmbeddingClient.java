package com.embedding.client;

import java.util.List;

import reactor.core.publisher.Mono;

public interface GeminiEmbeddingClient {

    Mono<List<Double>> generateEmbedding(String text);
}