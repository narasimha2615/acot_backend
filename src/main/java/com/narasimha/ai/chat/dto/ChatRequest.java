package com.narasimha.ai.chat.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO representing the incoming chat request from the client.
 * Uses Java 21 record for immutability and conciseness.
 *
 * Example JSON:
 * {
 *   "message": "What is React?"
 * }
 */
public record ChatRequest(

        @NotBlank(message = "Message must not be blank")
        String message

) {}
