package com.narasimha.ai.chat.provider.impl;

import java.util.List;
import java.util.Map;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.narasimha.ai.chat.dto.ChatRequest;
import com.narasimha.ai.chat.dto.ChatResponse;
import com.narasimha.ai.exception.AiProviderException;
import com.narasimha.ai.chat.provider.AiProvider;

import reactor.core.publisher.Flux;

/**
 * Gemini AI provider — supports both full and streaming responses.
 *
 * For streaming, we call streamGenerateContent WITHOUT alt=sse.
 * This returns a JSON array streamed as plain newline-delimited JSON objects.
 * We parse each JSON chunk and extract the text token to emit downstream.
 */
@Service
@ConditionalOnProperty(name = "ai.provider", havingValue = "gemini")
public class GeminiAiProvider implements AiProvider {

    private WebClient webClient;

    @Value("${gemini.api.base-url}")
    private String baseUrl;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.model}")
    private String model;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void init() {
        webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Content-Type", "application/json")
                .codecs(config -> config.defaultCodecs().maxInMemorySize(16 * 1024 * 1024))
                .build();
    }

    /**
     * Full blocking response.
     */
    @Override
    public ChatResponse chat(ChatRequest request) {
        try {
            Map<String, Object> response = webClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1beta/models/" + model + ":generateContent")
                            .queryParam("key", apiKey)
                            .build())
                    .bodyValue(buildRequestBody(request.message()))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            return new ChatResponse(extractTextFromMap(response));
        } catch (WebClientResponseException ex) {
            throw new AiProviderException("Gemini API error: " + ex.getStatusCode(), ex);
        } catch (Exception ex) {
            throw new AiProviderException("Unexpected error calling Gemini: " + ex.getMessage(), ex);
        }
    }

    /**
     * Streaming response.
     *
     * Uses streamGenerateContent WITHOUT alt=sse so Gemini returns raw
     * newline-delimited JSON (not SSE format). Each line is a JSON object
     * from which we extract the text token.
     *
     * Spring then wraps each emitted String as an SSE "data:" event for the frontend.
     */
    @Override
    public Flux<String> stream(ChatRequest request) {
        return webClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path("/v1beta/models/" + model + ":streamGenerateContent")
                        .queryParam("key", apiKey)
                        .queryParam("alt", "sse")
                        .build())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(buildRequestBody(request.message()))
                .retrieve()
                .bodyToFlux(org.springframework.core.io.buffer.DataBuffer.class)
                .map(buffer -> {
                    byte[] bytes = new byte[buffer.readableByteCount()];
                    buffer.read(bytes);
                    org.springframework.core.io.buffer.DataBufferUtils.release(buffer);
                    return new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
                })
                .flatMap(chunk -> Flux.fromArray(chunk.split("\n")))
                .map(String::trim)
                .filter(line -> line.startsWith("data:"))
                .map(line -> line.substring(5).trim())
                .map(this::extractTextFromJson)
                .filter(text -> text != null && !text.isEmpty())
                .onErrorMap(WebClientResponseException.class,
                        ex -> new AiProviderException("Gemini stream error: " + ex.getStatusCode()
                                + " " + ex.getResponseBodyAsString(), ex));
    }

    private Map<String, Object> buildRequestBody(String message) {
        return Map.of("contents", List.of(
                Map.of("parts", List.of(Map.of("text", message)))
        ));
    }

    /**
     * Extracts the text token from a single streamed JSON chunk.
     * Each chunk has the same structure as a full generateContent response.
     *
     * Path: candidates[0].content.parts[0].text
     */
    private String extractTextFromJson(String json) {
        try {
            // Strip leading comma if Gemini includes it (array element separator)
            String cleaned = json.startsWith(",") ? json.substring(1).trim() : json;
            JsonNode root = objectMapper.readTree(cleaned);
            JsonNode text = root
                    .path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text");
            return text.isMissingNode() ? "" : text.asText();
        } catch (Exception ex) {
            // Log and skip malformed chunks rather than crashing the stream
            return "";
        }
    }

    @SuppressWarnings("unchecked")
    private String extractTextFromMap(Map<String, Object> response) {
        if (response == null) throw new AiProviderException("Null response from Gemini", null);
        try {
            List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
            Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
            List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
            return (String) parts.get(0).get("text");
        } catch (Exception ex) {
            throw new AiProviderException("Failed to parse Gemini response: " + ex.getMessage(), ex);
        }
    }
}
