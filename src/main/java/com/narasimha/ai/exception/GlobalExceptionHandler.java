package com.narasimha.ai.exception;

import com.narasimha.ai.auth.dto.ApiResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Global exception handler for the entire application.
 * Provider-agnostic — handles authentication, authorization, validation,
 * database constraint, and AI provider exceptions using the uniform ApiResponse.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles validation failures triggered by @Valid on request bodies (Servlet-based).
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidationException(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.toList());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(errors, "Validation failed"));
    }

    /**
     * Handles validation failures triggered by @Valid on WebFlux reactive request bodies.
     */
    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<ApiResponse<Object>> handleWebExchangeBindException(WebExchangeBindException ex) {
        List<String> errors = ex.getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.toList());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(errors, "Validation failed"));
    }

    /**
     * Handles authentication failures like wrong credentials.
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Object>> handleBadCredentialsException(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(ex.getMessage(), "Authentication failed"));
    }

    /**
     * Handles permission/access denied exceptions from method-level security.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Object>> handleAccessDeniedException(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error("You do not have permission to access this resource", "Access denied"));
    }

    /**
     * Handles database unique constraint violations, like duplicate emails.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleDataIntegrityException(DataIntegrityViolationException ex) {
        String rootMsg = ex.getRootCause() != null ? ex.getRootCause().getMessage() : ex.getMessage();
        String errorMsg = "Database integrity violation";
        if (rootMsg != null && rootMsg.contains("users_email_key")) {
            errorMsg = "Email address is already registered";
        }
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResponse.error(errorMsg, "Database error"));
    }

    /**
     * Handles standard bad requests and argument exceptions.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalArgumentException(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(ex.getMessage(), "Bad request"));
    }

    /**
     * Handles application state conflicts.
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalStateException(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResponse.error(ex.getMessage(), "Conflict"));
    }

    /**
     * Handles failures from any AI provider (Gemini, OpenAI, etc.).
     */
    @ExceptionHandler(AiProviderException.class)
    public ResponseEntity<ApiResponse<Object>> handleAiProviderException(AiProviderException ex) {
        String message = ex.getMessage();
        if (message != null) {
            if (message.contains("503") || message.contains("high demand") || message.contains("UNAVAILABLE")) {
                message = "The AI model is currently experiencing high demand and is temporarily unavailable. Please try again in a few moments.";
            } else if (message.contains("429") || message.toLowerCase().contains("rate limit")
                    || message.toLowerCase().contains("quota")) {
                message = "API rate limit or quota exceeded. Please try again shortly.";
            }
        }
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(ApiResponse.error(message, "Upstream AI service error"));
    }

    /**
     * Fallback for any unhandled exception.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGenericException(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("An unexpected error occurred: " + ex.getMessage(), "Internal server error"));
    }
}
