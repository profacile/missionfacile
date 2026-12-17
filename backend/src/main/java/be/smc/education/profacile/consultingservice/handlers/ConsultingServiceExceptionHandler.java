package be.smc.education.profacile.consultingservice.handlers;

import be.smc.education.profacile.consultingservice.core.dto.response.ApiResponse;
import be.smc.education.profacile.consultingservice.core.exception.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.errors.DuplicateResourceException;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Specific exception handler for Consulting Service business logic
 */
@RestControllerAdvice
@Slf4j
public class ConsultingServiceExceptionHandler {

    // ========== BUSINESS LOGIC EXCEPTIONS ==========
    
    @ExceptionHandler(BusinessLogicException.class)
    public ResponseEntity<ApiResponse<?>> handleBusinessLogic(BusinessLogicException ex) {
        log.warn("Business rule violation: {}", ex.getMessage());
        return ResponseEntity.badRequest()
                .body(ApiResponse.error(ex.getMessage(), "BUSINESS_RULE_VIOLATION"));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> handleResourceNotFound(ResourceNotFoundException ex) {
        log.warn("Resource not found: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(ex.getMessage(), "RESOURCE_NOT_FOUND"));
    }

    @ExceptionHandler(InvalidProfileException.class)
    public ResponseEntity<ApiResponse<?>> handleInvalidProfile(InvalidProfileException ex) {
        log.warn("Invalid profile access: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error(ex.getMessage(), "INVALID_PROFILE"));
    }

    @ExceptionHandler(CompanyAccessException.class)
    public ResponseEntity<ApiResponse<?>> handleCompanyAccess(CompanyAccessException ex) {
        log.warn("Company access denied: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error(ex.getMessage(), "COMPANY_ACCESS_DENIED"));
    }

    @ExceptionHandler(ConsultantNotVerifiedException.class)
    public ResponseEntity<ApiResponse<?>> handleConsultantNotVerified(ConsultantNotVerifiedException ex) {
        log.warn("Consultant not verified: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error(ex.getMessage(), "CONSULTANT_NOT_VERIFIED"));
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiResponse<?>> handleDuplicateResource(DuplicateResourceException ex) {
        log.warn("Duplicate resource: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResponse.error(ex.getMessage(), "DUPLICATE_RESOURCE"));
    }

    @ExceptionHandler(MissionStatusException.class)
    public ResponseEntity<ApiResponse<?>> handleMissionStatus(MissionStatusException ex) {
        log.warn("Mission status error: {}", ex.getMessage());
        return ResponseEntity.badRequest()
                .body(ApiResponse.error(ex.getMessage(), "MISSION_STATUS_ERROR"));
    }

    @ExceptionHandler(ContractException.class)
    public ResponseEntity<ApiResponse<?>> handleContract(ContractException ex) {
        log.warn("Contract error: {}", ex.getMessage());
        return ResponseEntity.badRequest()
                .body(ApiResponse.error(ex.getMessage(), "CONTRACT_ERROR"));
    }

    // ========== VALIDATION EXCEPTIONS ==========
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<?>> handleValidation(MethodArgumentNotValidException ex) {
        log.warn("Validation error: {}", ex.getMessage());

        Map<String, String> fieldErrors = new HashMap<>();
        List<String> errorMessages = new ArrayList<>();

        ex.getBindingResult().getFieldErrors().forEach(error -> {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
            errorMessages.add(error.getField() + ": " + error.getDefaultMessage());
        });

        return ResponseEntity.badRequest()
                .body(ApiResponse.error("Validation failed", "VALIDATION_ERROR", fieldErrors));
    }

    // ========== SECURITY EXCEPTIONS ==========
    
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<?>> handleAccessDenied(AccessDeniedException ex) {
        log.warn("Access denied: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error("Access denied", "ACCESS_DENIED"));
    }

    // ========== GENERIC EXCEPTION ==========
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleGeneric(Exception ex) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Internal server error", "INTERNAL_ERROR"));
    }
}