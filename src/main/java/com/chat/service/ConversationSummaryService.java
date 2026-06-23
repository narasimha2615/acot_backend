package com.chat.service;

import com.chat.entity.Message;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

public interface ConversationSummaryService {
    Mono<String> summarizeConversation(UUID conversationId, List<Message> recentMessages, String currentSummary);
}
