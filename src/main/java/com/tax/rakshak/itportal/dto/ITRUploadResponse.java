package com.tax.rakshak.itportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response after ITR upload
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ITRUploadResponse {

    private Boolean success;
    private String message;
    
    private String acknowledgementNumber;
    private String transactionId;
    private LocalDateTime uploadedAt;
    
    private String status;             // UPLOADED, PROCESSING, ACCEPTED, REJECTED
    
    // Errors (if any)
    private String errorCode;
    private String errorMessage;
    private java.util.List<ValidationError> validationErrors;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ValidationError {
        private String field;
        private String error;
        private String suggestion;
    }
}

