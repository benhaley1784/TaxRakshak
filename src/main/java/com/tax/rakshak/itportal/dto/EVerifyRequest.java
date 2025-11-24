package com.tax.rakshak.itportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request for e-verification
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EVerifyRequest {

    private String acknowledgementNumber;
    private EVerifyMode verifyMode;
    
    // For Aadhaar OTP
    private String aadhaarNumber;      // Last 4 digits
    private String otp;
    
    // For Netbanking
    private String bankName;
    private String accountNumber;      // Last 4 digits
    
    // For EVC (Electronic Verification Code)
    private String evc;
    
    public enum EVerifyMode {
        AADHAAR_OTP("Aadhaar OTP"),
        NETBANKING("Net Banking"),
        DEMAT("Demat Account"),
        BANK_ACCOUNT("Bank Account EVC"),
        EVC_EMAIL("EVC via Email"),
        EVC_SMS("EVC via SMS");

        private final String description;

        EVerifyMode(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}

