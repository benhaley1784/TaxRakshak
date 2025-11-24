package com.tax.rakshak.itportal.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * OAuth2 token response from IT portal
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ITPortalAuthResponse {

    @JsonProperty("access_token")
    private String accessToken;
    
    @JsonProperty("refresh_token")
    private String refreshToken;
    
    @JsonProperty("token_type")
    private String tokenType;           // "Bearer"
    
    @JsonProperty("expires_in")
    private Integer expiresIn;          // Seconds
    
    private String scope;
    
    // Our fields
    private String pan;
    private LocalDateTime issuedAt;
    private LocalDateTime expiresAt;
}

