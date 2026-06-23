package com.narasimha.ai.chat.service;

import com.narasimha.ai.auth.entity.User;
import com.narasimha.ai.chat.entity.Conversation;
import com.narasimha.ai.chat.entity.ConversationContext;
import com.narasimha.ai.chat.entity.Message;
import com.narasimha.ai.transaction.dto.SearchFilters;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ConversationMemoryService {
    Mono<Conversation> getOrCreateConversation(UUID conversationId, User user);
    Mono<ConversationContext> getContext(UUID conversationId);
    Mono<ConversationContext> saveContext(ConversationContext context);
    Mono<Message> saveMessage(UUID conversationId, String role, String content, String rewrittenQuery);
    Mono<List<Message>> getRecentMessages(UUID conversationId, int limit);
    Mono<Map<String, Object>> getConversationHistory(UUID userId);
    Mono<Void> clearConversationHistory(UUID userId);
    
    // Serialization helpers for filters
    String serializeFilters(SearchFilters filters);
    SearchFilters deserializeFilters(String filtersJson);
}
