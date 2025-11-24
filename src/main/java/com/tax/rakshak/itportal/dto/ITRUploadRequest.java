package com.tax.rakshak.itportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request to upload ITR JSON
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ITRUploadRequest {

    private String pan;
    private String assessmentYear;
    private String itrType;            // ITR1, ITR2, ITR3, ITR4
    private String filingType;         // ORIGINAL, REVISED, BELATED
    
    // JSON content
    private String itrJson;            // Complete ITR JSON as string
    
    // Digital signature (if applicable)
    private Boolean digitallySign;
    private String dscFile;            // Base64 encoded DSC
    
    // Metadata
    private String filingSource;       // "TaxRakshak"
    private String preparerName;
    private String preparerPAN;
}

