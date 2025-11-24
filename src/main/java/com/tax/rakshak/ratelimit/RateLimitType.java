package com.tax.rakshak.ratelimit;

/**
 * Rate limit types for different operations
 */
public enum RateLimitType {
    /**
     * Document uploads - 10/hour for FREE, 100/hour for PRO
     */
    DOCUMENT_UPLOAD,
    
    /**
     * ITR filing - 3/day for FREE, unlimited for PRO
     */
    ITR_FILING,
    
    /**
     * API requests - 100/hour for FREE, 1000/hour for PRO
     */
    API_REQUEST,
    
    /**
     * OTP requests - 5/hour per phone
     */
    OTP_REQUEST,
    
    /**
     * Login attempts - 10/hour per IP
     */
    LOGIN_ATTEMPT,
    
    /**
     * Bot detection - High TPS from Indian IPs
     */
    BOT_DETECTION
}

