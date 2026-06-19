package com.narasimha.ai.transaction.embedding.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.narasimha.ai.transaction.embedding.GeminiEmbeddingClient;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class GeminiEmbeddingClientImpl
                implements GeminiEmbeddingClient {

        private WebClient webClient;

        @Value("${gemini.api.base-url}")
        private String baseUrl;

        @Value("${gemini.api.key}")
        private String apiKey;

        @PostConstruct
        public void init() {

                webClient = WebClient.builder()
                                .baseUrl(baseUrl)
                                .build();
        }

        @Override
        public Mono<List<Double>> generateEmbedding(
                        String text) {

                Map<String, Object> requestBody = Map.of(
                                "model",
                                "models/gemini-embedding-001",
                                "content",
                                Map.of("parts", List.of( Map.of("text",text))));

                return webClient.post()
                                .uri(uriBuilder -> uriBuilder
                                                .path("/v1beta/models/gemini-embedding-001:embedContent")
                                                .queryParam("key", apiKey)
                                                .build())
                                .bodyValue(requestBody)
                                .retrieve()
                                .bodyToMono(JsonNode.class)
                                .map(response -> {

                                        List<Double> embedding = new ArrayList<>();

                                        JsonNode values = response.path("embedding")
                                                        .path("values");

                                        values.forEach(node -> embedding.add(
                                                        node.asDouble()));

                                        return embedding;
                                });
        }
}