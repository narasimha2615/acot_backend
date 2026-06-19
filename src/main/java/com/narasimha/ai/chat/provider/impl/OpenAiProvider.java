package com.narasimha.ai.chat.provider.impl;

import com.narasimha.ai.chat.dto.ChatRequest;
import com.narasimha.ai.chat.dto.ChatResponse;
import com.narasimha.ai.exception.AiProviderException;
import com.narasimha.ai.chat.provider.AiProvider;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.Map;

import reactor.core.publisher.Flux;

/**
 * OpenAI provider implementation.
 *
 * Activated when application.properties contains:
 *   ai.provider=openai
 *
 * Handles OpenAI-specific request/response format.
 *
 * OpenAI API docs: https://platform.openai.com/docs/api-reference/chat
 */
@Service
@ConditionalOnProperty(name = "ai.provider", havingValue = "openai")
public class OpenAiProvider implements AiProvider {

    private WebClient webClient;

    @Value("${openai.api.base-url}")
    private String baseUrl;

    @Value("${openai.api.key}")
    private String apiKey;

    @Value("${openai.api.model}")
    private String model;

    @PostConstruct
    public void init() {
        webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Content-Type", "application/json")
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();
    }

    /**
     * Calls OpenAI Chat Completions API and returns the answer.
     */
    @Override
    public ChatResponse chat(ChatRequest request) {
        Map<String, Object> requestBody = buildRequestBody(request.message());

        try {
            Map<String, Object> response = webClient.post()
                    .uri("/v1/chat/completions")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            return new ChatResponse(extractAnswer(response));

        } catch (WebClientResponseException ex) {
            throw new AiProviderException(
                    "OpenAI API error: " + ex.getStatusCode() + " - " + ex.getResponseBodyAsString(), ex);
        } catch (Exception ex) {
            throw new AiProviderException("Unexpected error calling OpenAI: " + ex.getMessage(), ex);
        }
    }

    /**
     * Streaming not yet implemented for OpenAI — falls back to full response wrapped in Flux.
     */
    @Override
    public Flux<String> stream(ChatRequest request) {
        return Flux.just(chat(request).answer());
    }

    /**
     * Builds OpenAI-specific request payload.
     *
     * Expected format:
     * {
     *   "model": "gpt-4o-mini",
     *   "messages": [{ "role": "user", "content": "user message" }]
     * }
     */
    private Map<String, Object> buildRequestBody(String message) {
        return Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "user", "content", message)
                )
        );
    }

    /**
     * Parses OpenAI response structure:
     * choices[0] → message → content
     */
    @SuppressWarnings("unchecked")
    private String extractAnswer(Map<String, Object> response) {
        if (response == null) {
            throw new AiProviderException("Null response from OpenAI API", null);
        }
        try {
            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
            return (String) message.get("content");
        } catch (Exception ex) {
            throw new AiProviderException("Failed to parse OpenAI response: " + ex.getMessage(), ex);
        }
    }
}
