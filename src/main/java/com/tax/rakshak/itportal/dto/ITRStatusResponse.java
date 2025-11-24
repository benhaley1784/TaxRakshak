package com.tax.rakshak.itportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * ITR filing status
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ITRStatusResponse {

    private String acknowledgementNumber;
    private String pan;
    private String assessmentYear;
    private String itrType;
    
    private String status;             // UPLOADED, VERIFIED, PROCESSED, ACCEPTED, DEFECTIVE
    private String statusDescription;
    
    private LocalDateTime uploadedAt;
    private LocalDateTime verifiedAt;
    private LocalDateTime processedAt;
    
    private Boolean isVerified;
    private String verificationMode;
    
    // Processing details
    private String processingStatus;
    private List<ProcessingMessage> messages;
    
    // Refund details (if applicable)
    private Boolean refundDue;
    private String refundAmount;
    private String refundStatus;
    
    // Demand details (if applicable)
    private Boolean demandRaised;
    private String demandAmount;
    
    // ITR-V download
    private String itrVUrl;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProcessingMessage {
        private String messageType;    // INFO, WARNING, ERROR
        private String message;
        private LocalDateTime timestamp;
    }
}

