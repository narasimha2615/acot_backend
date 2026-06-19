package com.narasimha.ai.service.search.impl;

import com.narasimha.ai.dto.ParsedQuery;
import com.narasimha.ai.dto.SearchResultDto;
import com.narasimha.ai.service.search.GeminiProvider;
import com.narasimha.ai.service.search.SearchStrategy;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.Map;

/**
 * Strategy implementation for GENERAL_QUERY intent.
 */
@Component
public class GeneralChatStrategy implements SearchStrategy {

    private final GeminiProvider geminiProvider;

    public GeneralChatStrategy(GeminiProvider geminiProvider) {
        this.geminiProvider = geminiProvider;
    }

    @Override
    public boolean supports(String intent) {
        return "GENERAL_QUERY".equalsIgnoreCase(intent);
    }

    @Override
    public Mono<SearchResultDto> execute(ParsedQuery parsedQuery) {
        return Mono.fromCallable(() -> {
            long startTime = System.currentTimeMillis();
            
            // Direct conversational reply using Gemini
            String answer = geminiProvider.generateContent(parsedQuery.query());
            
            return new SearchResultDto(
                    answer,
                    Collections.emptyList(),
                    parsedQuery.filters(),
                    Map.of("executionTimeMs", System.currentTimeMillis() - startTime)
            );
        });
    }
}
