package com.chat.service;

import com.chat.dto.ChatRequest;
import com.chat.dto.ChatResponse;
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
