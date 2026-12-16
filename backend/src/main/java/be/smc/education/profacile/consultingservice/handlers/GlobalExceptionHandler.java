package be.smc.education.profacile.consultingservice.handlers;

import be.smc.education.profacile.consultingservice.core.dto.response.ApiResponse;
import be.smc.education.profacile.consultingservice.core.exception.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.errors.DuplicateResourceException;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Global exception handler for Consulting Service API
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    // ========== BUSINESS EXCEPTIONS ==========

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFoundException(
            ResourceNotFoundException ex, WebRequest request) {
        log.warn("Resource not found: {}", ex.getMessage());
        return createErrorResponse(ex.getMessage(), HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", request);
    }

    @ExceptionHandler(BusinessLogicException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessLogicException(
            BusinessLogicException ex, WebRequest request) {
        log.warn("Business logic violation: {}", ex.getMessage());
        return createErrorResponse(ex.getMessage(), HttpStatus.BAD_REQUEST, "BUSINESS_LOGIC_ERROR", request);
    }

    @ExceptionHandler(InvalidProfileException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidProfileException(
            InvalidProfileException ex, WebRequest request) {
        log.warn("Invalid profile access: {}", ex.getMessage());
        return createErrorResponse(ex.getMessage(), HttpStatus.FORBIDDEN, "INVALID_PROFILE", request);
    }

    @ExceptionHandler(CompanyAccessException.class)
    public ResponseEntity<ApiResponse<Void>> handleCompanyAccessException(
            CompanyAccessException ex, WebRequest request) {
        log.warn("Company access denied: {}", ex.getMessage());
        return createErrorResponse(ex.getMessage(), HttpStatus.FORBIDDEN, "COMPANY_ACCESS_DENIED", request);
    }

    @ExceptionHandler(ConsultantNotVerifiedException.class)
    public ResponseEntity<ApiResponse<Void>> handleConsultantNotVerifiedException(
            ConsultantNotVerifiedException ex, WebRequest request) {
        log.warn("Consultant not verified: {}", ex.getMessage());
        return createErrorResponse(ex.getMessage(), HttpStatus.FORBIDDEN, "CONSULTANT_NOT_VERIFIED", request);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiResponse<Void>> handleDuplicateResourceException(
            DuplicateResourceException ex, WebRequest request) {
        log.warn("Duplicate resource: {}", ex.getMessage());
        return createErrorResponse(ex.getMessage(), HttpStatus.CONFLICT, "DUPLICATE_RESOURCE", request);
    }

    @ExceptionHandler(RateLimitExceededException.class)
    public ResponseEntity<ApiResponse<Void>> handleRateLimitExceededException(
            RateLimitExceededException ex, WebRequest request) {
        log.warn("Rate limit exceeded: {}", ex.getMessage());
        return createErrorResponse(ex.getMessage(), HttpStatus.TOO_MANY_REQUESTS, "RATE_LIMIT_EXCEEDED", request);
    }

    // ========== VALIDATION EXCEPTIONS ==========

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationExceptions(
            MethodArgumentNotValidException ex, WebRequest request) {
        log.warn("Validation error: {}", ex.getMessage());

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        ApiResponse<Map<String, String>> response = ApiResponse.<Map<String, String>>builder()
                .success(false)
                .message("Validation failed")
                .data(errors)
                .timestamp(LocalDateTime.now())
                .build();

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(jakarta.validation.ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleConstraintViolationException(
            jakarta.validation.ConstraintViolationException ex, WebRequest request) {
        log.warn("Constraint violation: {}", ex.getMessage());

        Map<String, String> errors = ex.getConstraintViolations()
                .stream()
                .collect(Collectors.toMap(
                        violation -> violation.getPropertyPath().toString(),
                        jakarta.validation.ConstraintViolation::getMessage
                ));

        ApiResponse<Map<String, String>> response = ApiResponse.<Map<String, String>>builder()
                .success(false)
                .message("Validation failed")
                .data(errors)
                .timestamp(LocalDateTime.now())
                .build();

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    // ========== SECURITY EXCEPTIONS ==========

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadCredentialsException(
            BadCredentialsException ex, WebRequest request) {
        log.warn("Bad credentials: {}", ex.getMessage());
        return createErrorResponse("Invalid credentials", HttpStatus.UNAUTHORIZED, "BAD_CREDENTIALS", request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDeniedException(
            AccessDeniedException ex, WebRequest request) {
        log.warn("Access denied: {}", ex.getMessage());
        return createErrorResponse("Access denied", HttpStatus.FORBIDDEN, "ACCESS_DENIED", request);
    }

    // ========== HTTP EXCEPTIONS ==========

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException ex, WebRequest request) {
        log.warn("Malformed JSON request: {}", ex.getMessage());
        return createErrorResponse("Malformed JSON request", HttpStatus.BAD_REQUEST, "MALFORMED_JSON", request);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Void>> handleMissingServletRequestParameterException(
            MissingServletRequestParameterException ex, WebRequest request) {
        log.warn("Missing request parameter: {}", ex.getMessage());
        String message = String.format("Missing required parameter: %s", ex.getParameterName());
        return createErrorResponse(message, HttpStatus.BAD_REQUEST, "MISSING_PARAMETER", request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodArgumentTypeMismatchException(
            MethodArgumentTypeMismatchException ex, WebRequest request) {
        log.warn("Method argument type mismatch: {}", ex.getMessage());
        String message = String.format("Invalid value for parameter %s", ex.getName());
        return createErrorResponse(message, HttpStatus.BAD_REQUEST, "INVALID_PARAMETER_TYPE", request);
    }

    // ========== GENERIC EXCEPTION ==========

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex, WebRequest request) {
        log.error("Unexpected error occurred: {}", ex.getMessage(), ex);

        String message = "dev".equals(activeProfile) ? ex.getMessage() : "An unexpected error occurred";
        return createErrorResponse(message, HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", request);
    }

    // ========== UTILITY METHODS ==========

    private ResponseEntity<ApiResponse<Void>> createErrorResponse(
            String message, HttpStatus status, String errorCode, WebRequest request) {
        
        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(false)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();

        return new ResponseEntity<>(response, status);
    }
}