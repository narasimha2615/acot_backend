package com.narasimha.ai.service;

import com.narasimha.ai.dto.ChatRequest;
import com.narasimha.ai.dto.ChatResponse;
import reactor.core.publisher.Flux;

/**
 * Service interface for the chat feature.
 */
public interface ChatService {

    /** Full blocking response. */
    ChatResponse chat(ChatRequest request);

    /** Streaming response — emits text chunks as they arrive from the AI. */
    Flux<String> stream(ChatRequest request);
}
