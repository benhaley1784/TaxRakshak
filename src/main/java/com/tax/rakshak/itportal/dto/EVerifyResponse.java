package com.tax.rakshak.itportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response after e-verification
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EVerifyResponse {

    private Boolean success;
    private String message;
    
    private String acknowledgementNumber;
    private LocalDateTime verifiedAt;
    
    private String verificationMode;
    private String status;             // VERIFIED, PENDING, FAILED
    
    // ITR-V details
    private String itrVUrl;            // Download link
    private Boolean itrVGenerated;
}

