package com.narasimha.ai.chat.service;

import com.narasimha.ai.chat.entity.Message;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

public interface ConversationSummaryService {
    Mono<String> summarizeConversation(UUID conversationId, List<Message> recentMessages, String currentSummary);
}
