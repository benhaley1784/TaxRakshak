package com.tax.rakshak.payment;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Handler for Razorpay webhooks
 * Processes payment events and automatically upgrades users
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RazorpayWebhookHandler {

    private final RazorpayService razorpayService;
    private final PaymentService paymentService;
    private final PaymentRepository paymentRepository;
    private final ObjectMapper objectMapper;

    /**
     * Process webhook event
     */
    public void handleWebhookEvent(String payload, String signature) {
        log.info("Processing Razorpay webhook event");

        try {
            // Verify webhook signature
            if (!razorpayService.verifyWebhookSignature(payload, signature)) {
                log.error("Invalid webhook signature");
                throw new RuntimeException("Invalid webhook signature");
            }

            // Parse webhook payload
            JsonNode root = objectMapper.readTree(payload);
            String event = root.get("event").asText();

            log.info("Webhook event type: {}", event);

            // Route to appropriate handler
            switch (event) {
                case "payment.captured" -> handlePaymentCaptured(root);
                case "payment.failed" -> handlePaymentFailed(root);
                case "payment.authorized" -> handlePaymentAuthorized(root);
                case "subscription.activated" -> handleSubscriptionActivated(root);
                case "subscription.charged" -> handleSubscriptionCharged(root);
                case "subscription.cancelled" -> handleSubscriptionCancelled(root);
                case "subscription.paused" -> handleSubscriptionPaused(root);
                case "subscription.resumed" -> handleSubscriptionResumed(root);
                case "refund.created" -> handleRefundCreated(root);
                default -> log.warn("Unhandled webhook event: {}", event);
            }

        } catch (Exception e) {
            log.error("Error processing webhook", e);
            throw new RuntimeException("Webhook processing failed: " + e.getMessage());
        }
    }

    /**
     * Handle payment.captured event
     */
    private void handlePaymentCaptured(JsonNode root) {
        log.info("Handling payment.captured event");

        try {
            JsonNode paymentNode = root.get("payload").get("payment").get("entity");
            
            String paymentId = paymentNode.get("id").asText();
            String orderId = paymentNode.get("order_id").asText();
            BigDecimal amount = new BigDecimal(paymentNode.get("amount").asLong()).divide(new BigDecimal("100"));
            String method = paymentNode.get("method").asText();

            log.info("Payment captured: paymentId={}, orderId={}, amount={}", paymentId, orderId, amount);

            // Find payment
            Payment payment = paymentRepository.findByRazorpayOrderId(orderId)
                    .orElseThrow(() -> new RuntimeException("Payment not found: " + orderId));

            // Update payment details
            payment.setRazorpayPaymentId(paymentId);
            payment.setStatus(PaymentStatus.CAPTURED);
            payment.setPaidAt(LocalDateTime.now());
            payment.setPaymentMethod(method);
            payment.setWebhookVerified(true);
            payment.setWebhookReceivedAt(LocalDateTime.now());

            paymentRepository.save(payment);

            // Process successful payment and upgrade user
            paymentService.processSuccessfulPayment(payment);

            log.info("✅ Payment processed successfully and user upgraded to PREMIUM");

        } catch (Exception e) {
            log.error("Error handling payment.captured", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * Handle payment.failed event
     */
    private void handlePaymentFailed(JsonNode root) {
        log.warn("Handling payment.failed event");

        try {
            JsonNode paymentNode = root.get("payload").get("payment").get("entity");
            
            String paymentId = paymentNode.get("id").asText();
            String orderId = paymentNode.get("order_id").asText();
            String errorCode = paymentNode.has("error_code") ? paymentNode.get("error_code").asText() : "UNKNOWN";
            String errorDescription = paymentNode.has("error_description") ? 
                    paymentNode.get("error_description").asText() : "Payment failed";

            log.warn("Payment failed: paymentId={}, orderId={}, error={}", paymentId, orderId, errorCode);

            // Find payment
            Payment payment = paymentRepository.findByRazorpayOrderId(orderId)
                    .orElseThrow(() -> new RuntimeException("Payment not found: " + orderId));

            // Process failed payment
            paymentService.processFailedPayment(payment, errorCode, errorDescription);

        } catch (Exception e) {
            log.error("Error handling payment.failed", e);
        }
    }

    /**
     * Handle payment.authorized event
     */
    private void handlePaymentAuthorized(JsonNode root) {
        log.info("Handling payment.authorized event");

        try {
            JsonNode paymentNode = root.get("payload").get("payment").get("entity");
            String orderId = paymentNode.get("order_id").asText();

            Payment payment = paymentRepository.findByRazorpayOrderId(orderId)
                    .orElseThrow(() -> new RuntimeException("Payment not found: " + orderId));

            payment.setStatus(PaymentStatus.AUTHORIZED);
            paymentRepository.save(payment);

            log.info("Payment authorized: {}", orderId);

        } catch (Exception e) {
            log.error("Error handling payment.authorized", e);
        }
    }

    /**
     * Handle subscription.activated event
     */
    private void handleSubscriptionActivated(JsonNode root) {
        log.info("Handling subscription.activated event");
        // Subscription activation is handled in payment.captured
        log.info("Subscription activated (handled via payment)");
    }

    /**
     * Handle subscription.charged event
     */
    private void handleSubscriptionCharged(JsonNode root) {
        log.info("Handling subscription.charged event");
        
        try {
            JsonNode subscriptionNode = root.get("payload").get("subscription").get("entity");
            JsonNode paymentNode = root.get("payload").get("payment").get("entity");

            String subscriptionId = subscriptionNode.get("id").asText();
            String paymentId = paymentNode.get("id").asText();

            log.info("Subscription charged: subscriptionId={}, paymentId={}", subscriptionId, paymentId);

            // Process as regular payment
            if (paymentNode.has("order_id")) {
                handlePaymentCaptured(root);
            }

        } catch (Exception e) {
            log.error("Error handling subscription.charged", e);
        }
    }

    /**
     * Handle subscription.cancelled event
     */
    private void handleSubscriptionCancelled(JsonNode root) {
        log.warn("Handling subscription.cancelled event");
        
        try {
            JsonNode subscriptionNode = root.get("payload").get("subscription").get("entity");
            String subscriptionId = subscriptionNode.get("id").asText();

            log.info("Subscription cancelled via webhook: {}", subscriptionId);
            // Actual cancellation logic is in PaymentService

        } catch (Exception e) {
            log.error("Error handling subscription.cancelled", e);
        }
    }

    /**
     * Handle subscription.paused event
     */
    private void handleSubscriptionPaused(JsonNode root) {
        log.info("Handling subscription.paused event");
        log.info("Subscription paused");
    }

    /**
     * Handle subscription.resumed event
     */
    private void handleSubscriptionResumed(JsonNode root) {
        log.info("Handling subscription.resumed event");
        log.info("Subscription resumed");
    }

    /**
     * Handle refund.created event
     */
    private void handleRefundCreated(JsonNode root) {
        log.info("Handling refund.created event");
        
        try {
            JsonNode refundNode = root.get("payload").get("refund").get("entity");
            String paymentId = refundNode.get("payment_id").asText();

            log.info("Refund created for payment: {}", paymentId);

            Payment payment = paymentRepository.findByRazorpayPaymentId(paymentId)
                    .orElseThrow(() -> new RuntimeException("Payment not found: " + paymentId));

            payment.setStatus(PaymentStatus.REFUNDED);
            payment.setRefundedAt(LocalDateTime.now());
            paymentRepository.save(payment);

        } catch (Exception e) {
            log.error("Error handling refund.created", e);
        }
    }
}

