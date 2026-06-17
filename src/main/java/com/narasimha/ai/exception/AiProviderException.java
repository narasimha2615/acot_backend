package com.narasimha.ai.exception;

/**
 * Generic exception for any AI provider failure (Gemini, OpenAI, etc.).
 * Replaces the provider-specific GeminiApiException for a provider-agnostic design.
 */
public class AiProviderException extends RuntimeException {

    public AiProviderException(String message, Throwable cause) {
        super(message, cause);
    }
}
