package com.narasimha.ai.chat.service.impl;

import com.narasimha.ai.chat.entity.Message;
import com.narasimha.ai.chat.service.ConversationSummaryService;
import com.narasimha.ai.orchestrator.service.LLMService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ConversationSummaryServiceImpl implements ConversationSummaryService {

    private static final Logger log = LoggerFactory.getLogger(ConversationSummaryServiceImpl.class);

    private final LLMService llmService;

    public ConversationSummaryServiceImpl(LLMService llmService) {
        this.llmService = llmService;
    }

    @Override
    public Mono<String> summarizeConversation(UUID conversationId, List<Message> recentMessages, String currentSummary) {
        if (recentMessages == null || recentMessages.isEmpty()) {
            return Mono.justOrEmpty(currentSummary);
        }

        log.info("Generating conversation summary for conversation ID: {}", conversationId);

        String chatHistory = recentMessages.stream()
                .map(msg -> msg.getRole().toUpperCase() + ": " + msg.getContent())
                .collect(Collectors.joining("\n"));

        String prompt = """
                You are a conversation memory manager for STRATA, a Dubai Real Estate assistant.
                Read the following conversation history and the existing summary context (if any), and generate a clean, updated, compact JSON summary of the user's active preferences and context.

                Existing Summary Context:
                %s

                Recent Chat History:
                %s

                Return ONLY a valid JSON object matching the following structure (do NOT include any markdown code blocks, formatting, or extra text):
                {
                  "activeCommunity": "Downtown Dubai or null",
                  "activePropertyType": "Apartment/Villa/Townhouse or null",
                  "bedrooms": 2 or null,
                  "maxPrice": 3000000 or null,
                  "userGoal": "Investment/Buying/Renting/Comparison or null",
                  "comparisonCommunities": ["Dubai Marina", "Palm Jumeirah"],
                  "lastIntent": "SEARCH/COMPARE/ANALYZE/etc or null"
                }
                """.formatted(currentSummary != null ? currentSummary : "None", chatHistory);

        return llmService.generateText(prompt)
                .map(this::cleanJsonText)
                .onErrorResume(err -> {
                    log.error("Failed to generate conversation summary: {}", err.getMessage());
                    return Mono.justOrEmpty(currentSummary);
                });
    }

    private String cleanJsonText(String raw) {
        if (raw == null) {
            return "{}";
        }
        String cleaned = raw.trim();
        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceAll("^```[a-zA-Z]*\\s*", "");
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.replaceAll("\\s*```$", "");
        }
        return cleaned.trim();
    }
}
