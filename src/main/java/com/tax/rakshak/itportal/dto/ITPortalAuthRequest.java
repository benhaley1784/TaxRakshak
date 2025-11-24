package com.tax.rakshak.itportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Authentication request for IT e-filing portal
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ITPortalAuthRequest {

    private String pan;
    private String password;
    private String clientId;
    private String clientSecret;
    private String grantType;       // "password" or "authorization_code"
    
    // For OTP-based login
    private String mobileNumber;
    private String otp;
}

