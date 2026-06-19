package com.narasimha.ai.chat.service.impl;

import com.narasimha.ai.chat.dto.ChatRequest;
import com.narasimha.ai.chat.dto.ChatResponse;
import com.narasimha.ai.chat.provider.AiProvider;
import com.narasimha.ai.chat.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * ChatService implementation — provider-agnostic.
 * Delegates both regular and streaming calls to the active AiProvider bean.
 */
@Service
public class ChatServiceImpl implements ChatService {

    @Autowired
    private AiProvider aiProvider;

    @Override
    public ChatResponse chat(ChatRequest request) {
        return aiProvider.chat(request);
    }

    @Override
    public Flux<String> stream(ChatRequest request) {
        return aiProvider.stream(request);
    }
}
