package com.tax.rakshak.service;

import com.tax.rakshak.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;

/**
 * Service for OTP management using Redis
 * Provides secure OTP storage with automatic expiration
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RedisOtpService {

    private final RedisTemplate<String, Object> redisTemplate;
    private static final int OTP_LENGTH = 6;
    private static final long OTP_VALIDITY_MINUTES = 10;
    private static final int MAX_OTP_ATTEMPTS = 3;
    private static final long RESEND_COOLDOWN_SECONDS = 60;
    private static final SecureRandom RANDOM = new SecureRandom();

    // Redis key prefixes
    private static final String OTP_KEY_PREFIX = "otp:";
    private static final String OTP_ATTEMPTS_PREFIX = "otp_attempts:";
    private static final String RESEND_COOLDOWN_PREFIX = "otp_cooldown:";

    /**
     * Generate and store OTP in Redis
     */
    public String generateOtp(String phoneNumber) {
        String key = OTP_KEY_PREFIX + phoneNumber;
        String cooldownKey = RESEND_COOLDOWN_PREFIX + phoneNumber;

        // Check resend cooldown
        if (Boolean.TRUE.equals(redisTemplate.hasKey(cooldownKey))) {
            Long ttl = redisTemplate.getExpire(cooldownKey, TimeUnit.SECONDS);
            throw new BusinessException(
                    "Please wait " + ttl + " seconds before requesting a new OTP",
                    "OTP_COOLDOWN"
            );
        }

        // Generate OTP
        String otp = generateRandomOtp();

        // Store OTP in Redis with expiration
        redisTemplate.opsForValue().set(key, otp, OTP_VALIDITY_MINUTES, TimeUnit.MINUTES);

        // Set resend cooldown
        redisTemplate.opsForValue().set(cooldownKey, "1", RESEND_COOLDOWN_SECONDS, TimeUnit.SECONDS);

        // Reset attempts counter
        String attemptsKey = OTP_ATTEMPTS_PREFIX + phoneNumber;
        redisTemplate.delete(attemptsKey);

        log.info("Generated OTP for phone: {}", maskPhoneNumber(phoneNumber));
        return otp;
    }

    /**
     * Verify OTP from Redis
     */
    public boolean verifyOtp(String phoneNumber, String otp) {
        String key = OTP_KEY_PREFIX + phoneNumber;
        String attemptsKey = OTP_ATTEMPTS_PREFIX + phoneNumber;

        // Get stored OTP
        Object storedOtp = redisTemplate.opsForValue().get(key);

        if (storedOtp == null) {
            throw new BusinessException("OTP expired or not found", "OTP_NOT_FOUND");
        }

        // Check attempts
        Integer attempts = (Integer) redisTemplate.opsForValue().get(attemptsKey);
        if (attempts == null) {
            attempts = 0;
        }

        if (attempts >= MAX_OTP_ATTEMPTS) {
            // Delete OTP after max attempts
            redisTemplate.delete(key);
            redisTemplate.delete(attemptsKey);
            throw new BusinessException(
                    "Maximum OTP verification attempts exceeded. Please request a new OTP",
                    "MAX_OTP_ATTEMPTS_EXCEEDED"
            );
        }

        // Verify OTP
        if (!storedOtp.toString().equals(otp)) {
            // Increment attempts
            redisTemplate.opsForValue().increment(attemptsKey);
            redisTemplate.expire(attemptsKey, OTP_VALIDITY_MINUTES, TimeUnit.MINUTES);
            
            log.warn("Invalid OTP attempt for phone: {}", maskPhoneNumber(phoneNumber));
            return false;
        }

        // OTP is valid - delete from Redis
        redisTemplate.delete(key);
        redisTemplate.delete(attemptsKey);

        log.info("OTP verified successfully for phone: {}", maskPhoneNumber(phoneNumber));
        return true;
    }

    /**
     * Check if OTP exists for phone number
     */
    public boolean otpExists(String phoneNumber) {
        String key = OTP_KEY_PREFIX + phoneNumber;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    /**
     * Get remaining OTP validity time in seconds
     */
    public Long getOtpTtl(String phoneNumber) {
        String key = OTP_KEY_PREFIX + phoneNumber;
        return redisTemplate.getExpire(key, TimeUnit.SECONDS);
    }

    /**
     * Delete OTP from Redis
     */
    public void deleteOtp(String phoneNumber) {
        String key = OTP_KEY_PREFIX + phoneNumber;
        String attemptsKey = OTP_ATTEMPTS_PREFIX + phoneNumber;
        redisTemplate.delete(key);
        redisTemplate.delete(attemptsKey);
        log.info("Deleted OTP for phone: {}", maskPhoneNumber(phoneNumber));
    }

    /**
     * Generate random 6-digit OTP
     */
    private String generateRandomOtp() {
        int otp = 100000 + RANDOM.nextInt(900000);
        return String.valueOf(otp);
    }

    /**
     * Mask phone number for logging (security)
     */
    private String maskPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.length() < 4) {
            return "****";
        }
        return "******" + phoneNumber.substring(phoneNumber.length() - 4);
    }
}

