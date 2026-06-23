package com.narasimha.ai.orchestrator.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.narasimha.ai.orchestrator.service.LLMService;
import com.narasimha.ai.transaction.search.GeminiProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Implementation of LLMService using GeminiProvider.
 */
@Service
public class LLMServiceImpl implements LLMService {

    private static final Logger log = LoggerFactory.getLogger(LLMServiceImpl.class);

    private final GeminiProvider geminiProvider;
    private final ObjectMapper objectMapper;

    /**
     * Constructs LLMServiceImpl.
     *
     * @param geminiProvider generic Gemini provider
     * @param objectMapper Jackson ObjectMapper
     */
    public LLMServiceImpl(GeminiProvider geminiProvider, ObjectMapper objectMapper) {
        this.geminiProvider = geminiProvider;
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<String> generateText(String prompt) {
        return Mono.fromCallable(() -> geminiProvider.generateContent(prompt));
    }

    @Override
    public Flux<String> streamText(String prompt) {
        return geminiProvider.streamContent(prompt);
    }

    @Override
    public <T> Mono<T> generateStructured(String prompt, Class<T> responseType) {
        return Mono.fromCallable(() -> {
            String rawText = geminiProvider.generateContent(prompt);
            String cleanedJson = cleanJsonText(rawText);
            try {
                return objectMapper.readValue(cleanedJson, responseType);
            } catch (Exception e) {
                log.error("Failed to parse LLM structured output to type {}. Cleaned JSON: '{}'", 
                        responseType.getSimpleName(), cleanedJson, e);
                throw new RuntimeException("Malformed structured response from model: " + e.getMessage(), e);
            }
        });
    }

    private String cleanJsonText(String raw) {
        if (raw == null) {
            return "{}";
        }
        String cleaned = raw.trim();
        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceAll("^```[a-zA-Z]*\\s*", "");
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.replaceAll("\\s*```$", "");
        }
        return cleaned.trim();
    }
}
