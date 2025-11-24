package com.tax.rakshak.itrgen.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response containing generated ITR JSON
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ITRJsonResponse {

    private String itrType;
    private String assessmentYear;
    private String pan;
    
    // Generated JSON
    private String itrJson;
    private Integer jsonSize;
    
    // Validation
    private Boolean isValid;
    private String validationMessage;
    
    // Summary
    private ITRSummary summary;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ITRSummary {
        private String totalIncome;
        private String totalDeductions;
        private String taxableIncome;
        private String taxPayable;
        private String taxPaid;
        private String refundOrDemand;
        private String refundOrDemandAmount;
    }
}

