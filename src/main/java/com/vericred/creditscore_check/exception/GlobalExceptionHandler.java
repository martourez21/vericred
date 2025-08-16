package com.vericred.creditscore_check.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(RateLimitExceededException.class)
    public ResponseEntity<ErrorResponse> handleRateLimitExceeded(RateLimitExceededException ex, HttpServletRequest request) {
        ErrorResponse error = ErrorResponse.builder()
                .error("rate_limit_exceeded")
                .message("Rate limit exceeded. Please slow down your requests.")
                .statusCode(429)
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                //.retryAfterMs(ex.getRetryAfterMs())
                .build();

//        return ResponseEntity.status(429)
//                .header("Retry-After", String.valueOf(ex.getRetryAfterMs() / 1000))
//                .header("X-RateLimit-Remaining", "0")
//                .body(error);

        return ResponseEntity.status(429)
                .header("Retry-After", String.valueOf(1))
                .header("X-RateLimit-Remaining", "0")
                .body(error);
    }

    @ExceptionHandler(QuotaExceededException.class)
    public ResponseEntity<ErrorResponse> handleQuotaExceeded(QuotaExceededException ex, HttpServletRequest request) {
        ErrorResponse error = ErrorResponse.builder()
                .error("quota_exceeded")
                .message("Monthly quota exceeded. Please upgrade your subscription.")
                .statusCode(402)
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                //.quotaResetDate(ex.getQuotaResetDate())
                .build();

        return ResponseEntity.status(402).body(error);
    }

    @ExceptionHandler(InvalidApiKeyException.class)
    public ResponseEntity<ErrorResponse> handleInvalidApiKey(InvalidApiKeyException ex, HttpServletRequest request) {
        ErrorResponse error = ErrorResponse.builder()
                .error("invalid_api_key")
                .message("Invalid API key provided")
                .statusCode(401)
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(401).body(error);
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidation(ValidationException ex, HttpServletRequest request) {
        ErrorResponse error = ErrorResponse.builder()
                .error("validation_failed")
                .message("Request validation failed")
                .statusCode(400)
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .details(Map.of("validation_errors", ex.getValidationErrors()))
                .build();

        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        ErrorResponse error = ErrorResponse.builder()
                .error("validation_failed")
                .message("Request validation failed")
                .statusCode(400)
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .details(Map.of("field_errors", errors))
                .build();

        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(SubscriptionNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleSubscriptionNotFound(SubscriptionNotFoundException ex, HttpServletRequest request) {
        ErrorResponse error = ErrorResponse.builder()
                .error("subscription_not_found")
                .message(ex.getMessage())
                .statusCode(404)
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(404).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error occurred", ex);

        ErrorResponse error = ErrorResponse.builder()
                .error("internal_server_error")
                .message("An unexpected error occurred")
                .statusCode(500)
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(500).body(error);
    }
}