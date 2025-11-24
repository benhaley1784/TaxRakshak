package com.tax.rakshak.service;

import com.tax.rakshak.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * Brute force protection service using Redis
 * Prevents automated attacks on authentication endpoints
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BruteForceProtectionService {

    private final RedisTemplate<String, Object> redisTemplate;

    // Configuration
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final long LOGIN_BLOCK_DURATION_MINUTES = 30;
    
    private static final int MAX_OTP_REQUESTS = 3;
    private static final long OTP_BLOCK_DURATION_MINUTES = 60;

    // Redis key prefixes
    private static final String LOGIN_ATTEMPTS_PREFIX = "login_attempts:";
    private static final String LOGIN_BLOCKED_PREFIX = "login_blocked:";
    private static final String OTP_REQUESTS_PREFIX = "otp_requests:";
    private static final String OTP_BLOCKED_PREFIX = "otp_blocked:";

    /**
     * Record failed login attempt
     */
    public void recordLoginAttempt(String identifier) {
        String attemptsKey = LOGIN_ATTEMPTS_PREFIX + identifier;
        String blockedKey = LOGIN_BLOCKED_PREFIX + identifier;

        // Increment attempts
        Long attempts = redisTemplate.opsForValue().increment(attemptsKey);
        redisTemplate.expire(attemptsKey, LOGIN_BLOCK_DURATION_MINUTES, TimeUnit.MINUTES);

        if (attempts != null && attempts >= MAX_LOGIN_ATTEMPTS) {
            // Block the identifier
            redisTemplate.opsForValue().set(
                blockedKey, 
                "blocked", 
                LOGIN_BLOCK_DURATION_MINUTES, 
                TimeUnit.MINUTES
            );
            
            log.warn("Login blocked for identifier: {} due to {} failed attempts", 
                    maskIdentifier(identifier), attempts);
        }
    }

    /**
     * Check if login is blocked for identifier
     */
    public void checkLoginBlocked(String identifier) {
        String blockedKey = LOGIN_BLOCKED_PREFIX + identifier;

        if (Boolean.TRUE.equals(redisTemplate.hasKey(blockedKey))) {
            Long ttl = redisTemplate.getExpire(blockedKey, TimeUnit.MINUTES);
            throw new BusinessException(
                    "Too many failed login attempts. Account temporarily locked for " + 
                    ttl + " minutes.",
                    "LOGIN_BLOCKED",
                    HttpStatus.TOO_MANY_REQUESTS
            );
        }
    }

    /**
     * Reset login attempts on successful login
     */
    public void resetLoginAttempts(String identifier) {
        String attemptsKey = LOGIN_ATTEMPTS_PREFIX + identifier;
        String blockedKey = LOGIN_BLOCKED_PREFIX + identifier;
        redisTemplate.delete(attemptsKey);
        redisTemplate.delete(blockedKey);
    }

    /**
     * Record OTP request
     */
    public void recordOtpRequest(String phoneNumber, String ipAddress) {
        // Track by phone number
        recordOtpRequestByKey(OTP_REQUESTS_PREFIX + phoneNumber, OTP_BLOCKED_PREFIX + phoneNumber);
        
        // Track by IP address (prevent abuse from same IP)
        recordOtpRequestByKey(OTP_REQUESTS_PREFIX + "ip:" + ipAddress, OTP_BLOCKED_PREFIX + "ip:" + ipAddress);
    }

    /**
     * Check if OTP requests are blocked
     */
    public void checkOtpBlocked(String phoneNumber, String ipAddress) {
        // Check phone number
        checkBlockedByKey(OTP_BLOCKED_PREFIX + phoneNumber, 
                "Too many OTP requests from this phone number. Please try again later.");
        
        // Check IP address
        checkBlockedByKey(OTP_BLOCKED_PREFIX + "ip:" + ipAddress,
                "Too many OTP requests from this IP address. Please try again later.");
    }

    /**
     * Record OTP request by key
     */
    private void recordOtpRequestByKey(String requestsKey, String blockedKey) {
        Long requests = redisTemplate.opsForValue().increment(requestsKey);
        redisTemplate.expire(requestsKey, OTP_BLOCK_DURATION_MINUTES, TimeUnit.MINUTES);

        if (requests != null && requests >= MAX_OTP_REQUESTS) {
            redisTemplate.opsForValue().set(
                blockedKey,
                "blocked",
                OTP_BLOCK_DURATION_MINUTES,
                TimeUnit.MINUTES
            );
            log.warn("OTP requests blocked for key: {}", requestsKey);
        }
    }

    /**
     * Check if blocked by key
     */
    private void checkBlockedByKey(String blockedKey, String message) {
        if (Boolean.TRUE.equals(redisTemplate.hasKey(blockedKey))) {
            Long ttl = redisTemplate.getExpire(blockedKey, TimeUnit.MINUTES);
            throw new BusinessException(
                    message + " (Blocked for " + ttl + " minutes)",
                    "OTP_BLOCKED",
                    HttpStatus.TOO_MANY_REQUESTS
            );
        }
    }

    /**
     * Mask identifier for logging
     */
    private String maskIdentifier(String identifier) {
        if (identifier == null || identifier.length() < 4) {
            return "****";
        }
        return identifier.substring(0, 2) + "****" + 
               identifier.substring(identifier.length() - 2);
    }
}

