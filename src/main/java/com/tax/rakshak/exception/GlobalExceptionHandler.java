package com.tax.rakshak.exception;

import com.tax.rakshak.common.response.BaseResponse;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for all REST controllers
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handle validation errors
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse<Void>> handleValidationExceptions(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        
        log.error("Validation error on {}: {}", request.getRequestURI(), ex.getMessage());
        
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        BaseResponse.ErrorDetails errorDetails = BaseResponse.ErrorDetails.builder()
                .code("VALIDATION_ERROR")
                .detail("Input validation failed")
                .validationErrors(errors)
                .build();
        
        BaseResponse<Void> response = BaseResponse.error("Validation failed", errorDetails);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Handle authentication exceptions
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<BaseResponse<Void>> handleAuthenticationException(
            AuthenticationException ex,
            HttpServletRequest request) {
        
        log.error("Authentication error on {}: {}", request.getRequestURI(), ex.getMessage());
        
        BaseResponse.ErrorDetails errorDetails = BaseResponse.ErrorDetails.builder()
                .code("AUTHENTICATION_ERROR")
                .detail(ex.getMessage())
                .build();
        
        BaseResponse<Void> response = BaseResponse.error("Authentication failed", errorDetails);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    /**
     * Handle bad credentials
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<BaseResponse<Void>> handleBadCredentialsException(
            BadCredentialsException ex,
            HttpServletRequest request) {
        
        log.error("Bad credentials on {}: {}", request.getRequestURI(), ex.getMessage());
        
        BaseResponse.ErrorDetails errorDetails = BaseResponse.ErrorDetails.builder()
                .code("INVALID_CREDENTIALS")
                .detail("Invalid username or password")
                .build();
        
        BaseResponse<Void> response = BaseResponse.error("Invalid credentials", errorDetails);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    /**
     * Handle access denied exceptions
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<BaseResponse<Void>> handleAccessDeniedException(
            AccessDeniedException ex,
            HttpServletRequest request) {
        
        log.error("Access denied on {}: {}", request.getRequestURI(), ex.getMessage());
        
        BaseResponse.ErrorDetails errorDetails = BaseResponse.ErrorDetails.builder()
                .code("ACCESS_DENIED")
                .detail("You don't have permission to access this resource")
                .build();
        
        BaseResponse<Void> response = BaseResponse.error("Access denied", errorDetails);
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    /**
     * Handle rate limit exceeded
     */
    @ExceptionHandler(RequestNotPermitted.class)
    public ResponseEntity<BaseResponse<Void>> handleRateLimitException(
            RequestNotPermitted ex,
            HttpServletRequest request) {
        
        log.warn("Rate limit exceeded on {}", request.getRequestURI());
        
        BaseResponse.ErrorDetails errorDetails = BaseResponse.ErrorDetails.builder()
                .code("RATE_LIMIT_EXCEEDED")
                .detail("Too many requests. Please try again later.")
                .build();
        
        BaseResponse<Void> response = BaseResponse.error("Rate limit exceeded", errorDetails);
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(response);
    }

    /**
     * Handle custom business exceptions
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<BaseResponse<Void>> handleBusinessException(
            BusinessException ex,
            HttpServletRequest request) {
        
        log.error("Business exception on {}: {}", request.getRequestURI(), ex.getMessage());
        
        BaseResponse.ErrorDetails errorDetails = BaseResponse.ErrorDetails.builder()
                .code(ex.getErrorCode())
                .detail(ex.getMessage())
                .build();
        
        BaseResponse<Void> response = BaseResponse.error(ex.getMessage(), errorDetails);
        return ResponseEntity.status(ex.getHttpStatus()).body(response);
    }

    /**
     * Handle resource not found
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<BaseResponse<Void>> handleResourceNotFoundException(
            ResourceNotFoundException ex,
            HttpServletRequest request) {
        
        log.error("Resource not found on {}: {}", request.getRequestURI(), ex.getMessage());
        
        BaseResponse.ErrorDetails errorDetails = BaseResponse.ErrorDetails.builder()
                .code("RESOURCE_NOT_FOUND")
                .detail(ex.getMessage())
                .build();
        
        BaseResponse<Void> response = BaseResponse.error("Resource not found", errorDetails);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    /**
     * Handle all other exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<BaseResponse<Void>> handleGlobalException(
            Exception ex,
            HttpServletRequest request) {
        
        log.error("Unexpected error on {}: ", request.getRequestURI(), ex);
        
        BaseResponse.ErrorDetails errorDetails = BaseResponse.ErrorDetails.builder()
                .code("INTERNAL_SERVER_ERROR")
                .detail("An unexpected error occurred. Please try again later.")
                .build();
        
        BaseResponse<Void> response = BaseResponse.error("Internal server error", errorDetails);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}

