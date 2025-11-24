package com.tax.rakshak.payment;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduler to check and update expired subscriptions
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SubscriptionExpiryScheduler {

    private final PaymentService paymentService;

    /**
     * Check for expired subscriptions daily at 1 AM
     */
    @Scheduled(cron = "0 0 1 * * *")
    public void checkExpiredSubscriptions() {
        log.info("Running subscription expiry check...");
        
        try {
            paymentService.checkExpiredSubscriptions();
            log.info("Subscription expiry check completed");
        } catch (Exception e) {
            log.error("Error checking expired subscriptions", e);
        }
    }
}

