package com.narasimha.ai.chat.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.narasimha.ai.auth.entity.User;
import com.narasimha.ai.chat.entity.Conversation;
import com.narasimha.ai.chat.entity.ConversationContext;
import com.narasimha.ai.chat.entity.Message;
import com.narasimha.ai.chat.repository.ConversationContextRepository;
import com.narasimha.ai.chat.repository.ConversationRepository;
import com.narasimha.ai.chat.repository.MessageRepository;
import com.narasimha.ai.chat.service.ConversationMemoryService;
import com.narasimha.ai.transaction.dto.SearchFilters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ConversationMemoryServiceImpl implements ConversationMemoryService {

    private static final Logger log = LoggerFactory.getLogger(ConversationMemoryServiceImpl.class);

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final ConversationContextRepository contextRepository;
    private final ObjectMapper objectMapper;

    public ConversationMemoryServiceImpl(
            ConversationRepository conversationRepository,
            MessageRepository messageRepository,
            ConversationContextRepository contextRepository,
            ObjectMapper objectMapper) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.contextRepository = contextRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public Mono<Conversation> getOrCreateConversation(UUID conversationId, User user) {
        return Mono.fromCallable(() -> {
            return conversationRepository.findById(conversationId)
                    .orElseGet(() -> {
                        log.info("Creating new conversation with ID: {}", conversationId);
                        Conversation conversation = Conversation.builder()
                                .id(conversationId)
                                .user(user)
                                .title("New Conversation")
                                .createdAt(LocalDateTime.now())
                                .updatedAt(LocalDateTime.now())
                                .build();

                        ConversationContext context = ConversationContext.builder()
                                .conversation(conversation)
                                .lastUpdated(LocalDateTime.now())
                                .build();

                        conversation.setContext(context);

                        Conversation saved = conversationRepository.saveAndFlush(conversation);
                        return saved;
                    });
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<ConversationContext> getContext(UUID conversationId) {
        return Mono.fromCallable(() -> {
            return contextRepository.findById(conversationId)
                    .orElseThrow(() -> new IllegalArgumentException("Conversation context not found for ID: " + conversationId));
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    @Transactional
    public Mono<ConversationContext> saveContext(ConversationContext context) {
        return Mono.fromCallable(() -> {
            context.setLastUpdated(LocalDateTime.now());
            return contextRepository.saveAndFlush(context);
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    @Transactional
    public Mono<Message> saveMessage(UUID conversationId, String role, String content, String rewrittenQuery) {
        return Mono.fromCallable(() -> {
            Conversation conversation = conversationRepository.findById(conversationId)
                    .orElseThrow(() -> new IllegalArgumentException("Conversation not found for ID: " + conversationId));

            Message message = Message.builder()
                    .id(UUID.randomUUID())
                    .conversation(conversation)
                    .role(role)
                    .content(content)
                    .rewrittenQuery(rewrittenQuery)
                    .createdAt(LocalDateTime.now())
                    .build();

            Message saved = messageRepository.saveAndFlush(message);

            // Touch conversation timestamp
            conversation.setUpdatedAt(LocalDateTime.now());
            conversationRepository.saveAndFlush(conversation);

            return saved;
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<List<Message>> getRecentMessages(UUID conversationId, int limit) {
        return Mono.fromCallable(() -> {
            List<Message> messages = messageRepository.findRecentByConversationId(conversationId, PageRequest.of(0, limit));
            // Return in chronological order
            Collections.reverse(messages);
            return messages;
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public String serializeFilters(SearchFilters filters) {
        if (filters == null) return null;
        try {
            return objectMapper.writeValueAsString(filters);
        } catch (Exception e) {
            log.error("Failed to serialize SearchFilters", e);
            return null;
        }
    }

    @Override
    public SearchFilters deserializeFilters(String filtersJson) {
        if (filtersJson == null || filtersJson.isBlank()) {
            return new SearchFilters(null, null, null, null, null, null, null, null, null, null, null, null, Collections.emptyList(), Collections.emptyList());
        }
        try {
            return objectMapper.readValue(filtersJson, SearchFilters.class);
        } catch (Exception e) {
            log.error("Failed to deserialize SearchFilters", e);
            return new SearchFilters(null, null, null, null, null, null, null, null, null, null, null, null, Collections.emptyList(), Collections.emptyList());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<Map<String, Object>> getConversationHistory(UUID userId) {
        return Mono.fromCallable(() -> {
            List<Conversation> conversations = conversationRepository.findByUser_IdOrderByUpdatedAtDesc(userId);
            if (conversations.isEmpty()) {
                return Map.of(
                        "conversationId", "",
                        "messages", (Object) Collections.emptyList()
                );
            }
            Conversation latest = conversations.get(0);
            List<Message> messages = messageRepository.findByConversation_IdOrderByCreatedAtAsc(latest.getId());

            List<Map<String, Object>> messageList = messages.stream().map(m -> {
                Map<String, Object> msg = new HashMap<>();
                msg.put("id", m.getId().toString());
                msg.put("role", m.getRole());
                msg.put("content", m.getContent());
                msg.put("createdAt", m.getCreatedAt().toString());
                return msg;
            }).collect(Collectors.toList());

            Map<String, Object> result = new HashMap<>();
            result.put("conversationId", latest.getId().toString());
            result.put("messages", messageList);
            return result;
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    @Transactional
    public Mono<Void> clearConversationHistory(UUID userId) {
        return Mono.fromRunnable(() -> {
            List<Conversation> conversations = conversationRepository.findByUser_IdOrderByUpdatedAtDesc(userId);
            if (!conversations.isEmpty()) {
                for (Conversation conv : conversations) {
                    conversationRepository.delete(conv);
                }
            }
        }).subscribeOn(Schedulers.boundedElastic()).then();
    }
}
