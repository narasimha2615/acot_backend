package com.narasimha.ai.chat.dto;

/**
 * DTO representing the outgoing chat response sent back to the client.
 * Uses Java 21 record for immutability.
 *
 * Example JSON:
 * {
 *   "answer": "React is a JavaScript library for building user interfaces..."
 * }
 */
public record ChatResponse(

        String answer

) {}
