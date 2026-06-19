package com.narasimha.ai.chat.provider;

import com.narasimha.ai.chat.dto.ChatRequest;
import com.narasimha.ai.chat.dto.ChatResponse;
import reactor.core.publisher.Flux;

/**
 * Strategy interface for AI provider implementations.
 *
 * Each provider (Gemini, OpenAI, etc.) implements this interface.
 * The correct implementation is selected at runtime based on the
 * 'ai.provider' property in application.properties.
 *
 * To add a new provider:
 * 1. Create a new class implementing this interface
 * 2. Annotate it with @Service and @ConditionalOnProperty(name = "ai.provider", havingValue = "your-provider")
 * 3. Set ai.provider=your-provider in application.properties
 * — No other code changes needed.
 */
public interface AiProvider {

    /**
     * Send a message and return the full response (non-streaming).
     */
    ChatResponse chat(ChatRequest request);

    /**
     * Send a message and return a stream of text chunks as they arrive from the AI.
     * Each emitted String is a partial token/chunk of the final answer.
     */
    Flux<String> stream(ChatRequest request);
}
