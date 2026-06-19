package com.narasimha.ai.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Global exception handler for the entire application.
 * Provider-agnostic — handles AiProviderException regardless of which provider
 * is active.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles validation failures triggered by @Valid on request bodies.
     * Returns 400 Bad Request with field-level error details.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        error -> error.getField(),
                        error -> error.getDefaultMessage(),
                        (existing, replacement) -> existing));
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Validation failed", fieldErrors);
    }

    /**
     * Handles failures from any AI provider (Gemini, OpenAI, etc.).
     * Returns 502 Bad Gateway — upstream service failure.
     */
    @ExceptionHandler(AiProviderException.class)
    public ResponseEntity<Map<String, Object>> handleAiProviderException(AiProviderException ex) {
        String message = ex.getMessage();
        if (message != null) {
            if (message.contains("503") || message.contains("high demand") || message.contains("UNAVAILABLE")) {
                message = "The AI model is currently experiencing high demand and is temporarily unavailable. Please try again in a few moments.";
            } else if (message.contains("429") || message.toLowerCase().contains("rate limit")
                    || message.toLowerCase().contains("quota")) {
                message = "API rate limit or quota exceeded. Please try again shortly.";
            }
        }
        return buildErrorResponse(HttpStatus.BAD_GATEWAY, message, null);
    }

    /**
     * Fallback for any unhandled exception.
     * Returns 500 Internal Server Error.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred: " + ex.getMessage(), null);
    }

    /**
     * Builds a consistent error response structure:
     * {
     * "timestamp": "...",
     * "status": 400,
     * "error": "...",
     * "details": { ... }
     * }
     */
    private ResponseEntity<Map<String, Object>> buildErrorResponse(
            HttpStatus status, String error, Object details) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", error);
        if (details != null) {
            body.put("details", details);
        }
        return ResponseEntity.status(status).body(body);
    }
}
