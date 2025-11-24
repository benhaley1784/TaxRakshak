package com.tax.rakshak.payment;

import com.tax.rakshak.user.User;
import com.tax.rakshak.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Service for managing payments and user upgrades
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final RazorpayService razorpayService;

    /**
     * Process successful payment and upgrade user
     */
    @Transactional
    public void processSuccessfulPayment(Payment payment) {
        log.info("Processing successful payment: {}", payment.getId());

        // Get user
        User user = userRepository.findById(payment.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found: " + payment.getUserId()));

        if (payment.getPaymentType() == PaymentType.SUBSCRIPTION && payment.getSubscriptionPlan() != null) {
            // Create or update subscription
            Subscription subscription = subscriptionRepository.findByUserId(user.getId())
                    .orElse(Subscription.builder()
                            .userId(user.getId())
                            .totalPayments(0)
                            .successfulPayments(0)
                            .failedPayments(0)
                            .autoRenew(true)
                            .build());

            subscription.setRazorpaySubscriptionId(payment.getRazorpaySubscriptionId());
            subscription.setPlan(payment.getSubscriptionPlan());
            subscription.setStatus(Subscription.SubscriptionStatus.ACTIVE);
            subscription.setAmount(payment.getAmount());
            subscription.setCurrency(payment.getCurrency());
            subscription.setStartDate(LocalDateTime.now());
            subscription.setEndDate(LocalDateTime.now().plusDays(payment.getSubscriptionPlan().getDurationDays()));
            subscription.setTotalPayments(subscription.getTotalPayments() + 1);
            subscription.setSuccessfulPayments(subscription.getSuccessfulPayments() + 1);

            subscriptionRepository.save(subscription);

            log.info("Subscription created/updated for user: {}", user.getId());
        }

        // Upgrade user to PREMIUM
        if (!user.getRoles().contains(User.Role.PREMIUM)) {
            user.getRoles().add(User.Role.PREMIUM);
            userRepository.save(user);
            
            log.info("✅ User {} upgraded to PREMIUM", user.getId());
        }

        // Send confirmation email (placeholder)
        // emailService.sendPaymentConfirmation(user, payment);
    }

    /**
     * Process failed payment
     */
    @Transactional
    public void processFailedPayment(Payment payment, String errorCode, String errorDescription) {
        log.warn("Processing failed payment: {}, error: {}", payment.getId(), errorCode);

        payment.setStatus(PaymentStatus.FAILED);
        payment.setErrorCode(errorCode);
        payment.setErrorDescription(errorDescription);
        paymentRepository.save(payment);

        // Update subscription if applicable
        if (payment.getRazorpaySubscriptionId() != null) {
            subscriptionRepository.findByRazorpaySubscriptionId(payment.getRazorpaySubscriptionId())
                    .ifPresent(subscription -> {
                        subscription.setFailedPayments(subscription.getFailedPayments() + 1);
                        
                        // Halt subscription after 3 failed payments
                        if (subscription.getFailedPayments() >= 3) {
                            subscription.setStatus(Subscription.SubscriptionStatus.HALTED);
                            log.warn("Subscription halted due to failed payments: {}", subscription.getId());
                        }
                        
                        subscriptionRepository.save(subscription);
                    });
        }

        // Send failure notification (placeholder)
        // emailService.sendPaymentFailureNotification(user, payment);
    }

    /**
     * Check and update expired subscriptions
     */
    @Transactional
    public void checkExpiredSubscriptions() {
        log.info("Checking for expired subscriptions...");

        java.util.List<Subscription> expiredSubscriptions = 
                subscriptionRepository.findExpiredSubscriptions(LocalDateTime.now());

        for (Subscription subscription : expiredSubscriptions) {
            subscription.setStatus(Subscription.SubscriptionStatus.EXPIRED);
            subscriptionRepository.save(subscription);

            // Downgrade user from PREMIUM
            userRepository.findById(subscription.getUserId()).ifPresent(user -> {
                if (user.getRoles().contains(User.Role.PREMIUM)) {
                    user.getRoles().remove(User.Role.PREMIUM);
                    userRepository.save(user);
                    
                    log.info("User {} downgraded from PREMIUM due to expired subscription", user.getId());
                }
            });
        }

        log.info("Processed {} expired subscriptions", expiredSubscriptions.size());
    }

    /**
     * Cancel user subscription
     */
    @Transactional
    public void cancelSubscription(Long userId, String reason) {
        log.info("Cancelling subscription for user: {}, reason: {}", userId, reason);

        Subscription subscription = subscriptionRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("No active subscription found"));

        // Cancel in Razorpay
        if (subscription.getRazorpaySubscriptionId() != null) {
            razorpayService.cancelSubscription(subscription.getRazorpaySubscriptionId());
        }

        subscription.setStatus(Subscription.SubscriptionStatus.CANCELLED);
        subscription.setCancelledAt(LocalDateTime.now());
        subscription.setCancellationReason(reason);
        subscription.setAutoRenew(false);

        subscriptionRepository.save(subscription);

        log.info("Subscription cancelled for user: {}", userId);
    }

    /**
     * Get user's active subscription
     */
    public Subscription getUserSubscription(Long userId) {
        return subscriptionRepository.findByUserId(userId).orElse(null);
    }
}

