package com.tax.rakshak.service;

import com.tax.rakshak.exception.BusinessException;
import com.tax.rakshak.user.User;
import com.tax.rakshak.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

/**
 * Service for OTP generation and verification
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OtpService {

    private final UserRepository userRepository;
    private static final int OTP_LENGTH = 6;
    private static final int OTP_VALIDITY_MINUTES = 10;
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Generate OTP for user
     */
    @Transactional
    public String generateOtp(User user) {
        String otp = generateRandomOtp();
        
        user.setOtpCode(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(OTP_VALIDITY_MINUTES));
        user.setOtpVerified(false);
        
        userRepository.save(user);
        
        log.info("Generated OTP for user: {}", user.getUsername());
        return otp;
    }

    /**
     * Verify OTP for user
     */
    @Transactional
    public boolean verifyOtp(User user, String otp) {
        if (user.getOtpCode() == null) {
            throw new BusinessException("No OTP found for this user", "OTP_NOT_FOUND");
        }

        if (user.getOtpExpiry() == null || LocalDateTime.now().isAfter(user.getOtpExpiry())) {
            throw new BusinessException("OTP has expired", "OTP_EXPIRED");
        }

        if (!user.getOtpCode().equals(otp)) {
            log.warn("Invalid OTP attempt for user: {}", user.getUsername());
            return false;
        }

        // OTP is valid, activate account
        user.activateAccount();
        userRepository.save(user);
        
        log.info("OTP verified successfully for user: {}", user.getUsername());
        return true;
    }

    /**
     * Resend OTP to user
     */
    @Transactional
    public String resendOtp(User user) {
        if (user.getOtpExpiry() != null && LocalDateTime.now().isBefore(user.getOtpExpiry())) {
            throw new BusinessException(
                    "Previous OTP is still valid. Please wait before requesting a new one.",
                    "OTP_STILL_VALID"
            );
        }

        return generateOtp(user);
    }

    /**
     * Generate random OTP
     */
    private String generateRandomOtp() {
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < OTP_LENGTH; i++) {
            otp.append(RANDOM.nextInt(10));
        }
        return otp.toString();
    }

    /**
     * Check if OTP is expired and clean up
     */
    @Transactional
    public void cleanupExpiredOtps() {
        LocalDateTime now = LocalDateTime.now();
        var usersWithExpiredOtp = userRepository.findUsersWithExpiredOtp(now);
        
        usersWithExpiredOtp.forEach(user -> {
            user.setOtpCode(null);
            user.setOtpExpiry(null);
        });
        
        if (!usersWithExpiredOtp.isEmpty()) {
            userRepository.saveAll(usersWithExpiredOtp);
            log.info("Cleaned up {} expired OTPs", usersWithExpiredOtp.size());
        }
    }

    /**
     * Unlock accounts whose lock period has expired
     */
    @Transactional
    public void unlockExpiredLocks() {
        LocalDateTime now = LocalDateTime.now();
        var lockedAccounts = userRepository.findLockedAccountsToUnlock(now);
        
        lockedAccounts.forEach(user -> {
            user.setAccountNonLocked(true);
            user.setLockedUntil(null);
            user.setFailedLoginAttempts(0);
        });
        
        if (!lockedAccounts.isEmpty()) {
            userRepository.saveAll(lockedAccounts);
            log.info("Unlocked {} accounts", lockedAccounts.size());
        }
    }
}

