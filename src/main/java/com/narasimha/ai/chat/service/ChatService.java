package com.narasimha.ai.chat.service;

import com.narasimha.ai.chat.dto.ChatRequest;
import com.narasimha.ai.chat.dto.ChatResponse;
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
