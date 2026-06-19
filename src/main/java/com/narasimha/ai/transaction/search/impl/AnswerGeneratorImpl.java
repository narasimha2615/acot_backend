package com.narasimha.ai.transaction.search.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.narasimha.ai.transaction.dto.ParsedQuery;
import com.narasimha.ai.transaction.dto.SearchResultDto;
import com.narasimha.ai.transaction.search.AnswerGenerator;
import com.narasimha.ai.transaction.search.GeminiProvider;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

/**
 * Implementation of AnswerGenerator using GeminiProvider.
 */
@Service
public class AnswerGeneratorImpl implements AnswerGenerator {

    private final GeminiProvider geminiProvider;
    private final ObjectMapper objectMapper;

    /**
     * Constructs AnswerGeneratorImpl.
     *
     * @param geminiProvider generic Gemini content generator
     * @param objectMapper Jackson ObjectMapper for serializing results to prompts
     */
    public AnswerGeneratorImpl(GeminiProvider geminiProvider, ObjectMapper objectMapper) {
        this.geminiProvider = geminiProvider;
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<String> generateAnswer(ParsedQuery parsedQuery, SearchResultDto rawResults) {
        return Mono.fromCallable(() -> {
            String resultsJson;
            try {
                if (rawResults.results() != null && !rawResults.results().isEmpty()) {
                    resultsJson = objectMapper.writeValueAsString(rawResults.results());
                } else {
                    resultsJson = objectMapper.writeValueAsString(rawResults.stats());
                }
            } catch (Exception e) {
                resultsJson = "[]";
            }

            String prompt = """
                    You are a professional real estate investment advisor specializing in the Dubai Real Estate market.
                    Your goal is to synthesize a professional, conversational summary response based on the search results retrieved from our database for the user's query.

                    User's Question: "%s"
                    Detected Intent: %s
                    Retrieved Data/Results:
                    %s

                    Guidelines:
                    - Write a clear, concise, and helpful natural language summary answer.
                    - Highlight key matches (like price range, projects, community, or average statistics).
                    - Never mention database details, technical query structures, PGVector, similarity scores, SQL, or other internal implementation details.
                    - If no results were found, suggest alternatives or guide the user politely.
                    - Sound professional, polite, and market-savvy.
                    """.formatted(parsedQuery.query(), parsedQuery.intent().intent(), resultsJson);

            return geminiProvider.generateContent(prompt);
        });
    }
}
