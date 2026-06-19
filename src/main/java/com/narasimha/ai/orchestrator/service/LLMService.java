package com.narasimha.ai.orchestrator.service;

import reactor.core.publisher.Mono;

/**
 * Service representing the unified LLM interaction layer.
 */
public interface LLMService {

    /**
     * Sends the prompt to the model and returns raw text response.
     *
     * @param prompt query text
     * @return model's text output wrapped in Mono
     */
    Mono<String> generateText(String prompt);

    /**
     * Sends the prompt to the model, expects JSON, and deserializes it to the specified class.
     *
     * @param prompt query text
     * @param responseType target class class type
     * @param <T> type parameter
     * @return deserialized object wrapped in Mono
     */
    <T> Mono<T> generateStructured(String prompt, Class<T> responseType);
}
