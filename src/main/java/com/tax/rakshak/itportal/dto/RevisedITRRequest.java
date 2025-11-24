package com.tax.rakshak.itportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request to file revised ITR (Section 139(5))
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RevisedITRRequest {

    private String originalAcknowledgementNumber;
    private String pan;
    private String assessmentYear;
    private String itrType;
    
    // Reason for revision
    private String revisionReason;
    private String revisionDetails;
    
    // New ITR JSON
    private String revisedItrJson;
    
    // Original filing date
    private String originalFilingDate;
}

