package com.narasimha.ai.transaction.embedding;

import java.util.List;

import reactor.core.publisher.Mono;

public interface GeminiEmbeddingClient {

    Mono<List<Double>> generateEmbedding(String text);
}