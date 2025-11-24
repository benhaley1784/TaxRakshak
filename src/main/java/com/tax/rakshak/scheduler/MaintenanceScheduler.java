package com.tax.rakshak.scheduler;

import com.tax.rakshak.service.OtpService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduled tasks for maintenance operations
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MaintenanceScheduler {

    private final OtpService otpService;

    /**
     * Clean up expired OTPs every hour
     */
    @Scheduled(cron = "0 0 * * * *") // Every hour
    public void cleanupExpiredOtps() {
        log.debug("Running expired OTP cleanup task");
        otpService.cleanupExpiredOtps();
    }

    /**
     * Unlock accounts with expired lock periods every 15 minutes
     */
    @Scheduled(cron = "0 */15 * * * *") // Every 15 minutes
    public void unlockExpiredAccounts() {
        log.debug("Running expired account lock cleanup task");
        otpService.unlockExpiredLocks();
    }
}

