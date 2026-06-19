package com.narasimha.ai.chat.controller;

import com.narasimha.ai.chat.dto.ChatRequest;
import com.narasimha.ai.chat.dto.ChatResponse;
import com.narasimha.ai.chat.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Reactive REST Controller running on Netty via Spring WebFlux.
 * Both endpoints work natively with Flux/Mono — SSE streaming works out of the box.
 */
@RestController
@RequestMapping("/api")
public class ChatController {

    @Autowired
    private ChatService chatService;

    /**
     * POST /api/chat — standard JSON response.
     */
    @PostMapping("/chat")
    public Mono<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        return Mono.fromCallable(() -> chatService.chat(request));
    }

    /**
     * POST /api/chat/stream — SSE streaming response.
     * Each emitted String token is sent as a separate SSE "data:" event.
     * Netty flushes each event immediately as it arrives from Gemini.
     */
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamChat(@Valid @RequestBody ChatRequest request) {
        return chatService.stream(request)
                .concatWith(Flux.just("[DONE]"));
    }
}
