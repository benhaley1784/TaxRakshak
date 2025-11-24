package com.tax.rakshak.payment;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tax.rakshak.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;

/**
 * Service for Razorpay payment integration
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RazorpayService {

    @Value("${app.razorpay.key-id}")
    private String razorpayKeyId;

    @Value("${app.razorpay.key-secret}")
    private String razorpayKeySecret;

    @Value("${app.razorpay.webhook-secret}")
    private String webhookSecret;

    @Value("${app.razorpay.currency:INR}")
    private String currency;

    @Value("${app.razorpay.receipt-prefix:TXRKSF_}")
    private String receiptPrefix;

    private final PaymentRepository paymentRepository;
    private final ObjectMapper objectMapper;

    /**
     * Create Razorpay payment order
     */
    public Map<String, Object> createOrder(Long userId, BigDecimal amount, SubscriptionPlan plan, String userEmail, String userContact) {
        log.info("Creating Razorpay order for user: {}, amount: {}, plan: {}", userId, amount, plan);

        try {
            // Generate unique receipt ID
            String receipt = receiptPrefix + System.currentTimeMillis();
            
            // Create order (in production, use actual Razorpay SDK)
            String orderId = "order_" + generateRandomId();

            // Create payment record
            Payment payment = Payment.builder()
                    .userId(userId)
                    .razorpayOrderId(orderId)
                    .paymentType(plan != null ? PaymentType.SUBSCRIPTION : PaymentType.ONE_TIME)
                    .subscriptionPlan(plan)
                    .amount(amount)
                    .currency(currency)
                    .status(PaymentStatus.CREATED)
                    .description(plan != null ? plan.getDisplayName() : "One-time payment")
                    .email(userEmail)
                    .contact(userContact)
                    .webhookVerified(false)
                    .build();

            paymentRepository.save(payment);

            // Return order details for frontend
            Map<String, Object> orderDetails = new HashMap<>();
            orderDetails.put("orderId", orderId);
            orderDetails.put("amount", amount.multiply(new BigDecimal("100")).longValue()); // Paise
            orderDetails.put("currency", currency);
            orderDetails.put("receipt", receipt);
            orderDetails.put("keyId", razorpayKeyId);
            orderDetails.put("name", "TaxRakshak");
            orderDetails.put("description", payment.getDescription());
            orderDetails.put("prefill", Map.of(
                    "email", userEmail != null ? userEmail : "",
                    "contact", userContact != null ? userContact : ""
            ));

            log.info("Order created successfully: {}", orderId);
            return orderDetails;

        } catch (Exception e) {
            log.error("Error creating Razorpay order", e);
            throw new BusinessException("Failed to create payment order: " + e.getMessage());
        }
    }

    /**
     * Verify payment signature
     */
    public boolean verifyPaymentSignature(String orderId, String paymentId, String signature) {
        try {
            String payload = orderId + "|" + paymentId;
            String expectedSignature = calculateHmacSha256(payload, razorpayKeySecret);
            
            boolean isValid = expectedSignature.equals(signature);
            
            if (isValid) {
                log.info("Payment signature verified successfully for payment: {}", paymentId);
            } else {
                log.warn("Invalid payment signature for payment: {}", paymentId);
            }
            
            return isValid;
            
        } catch (Exception e) {
            log.error("Error verifying payment signature", e);
            return false;
        }
    }

    /**
     * Verify webhook signature
     */
    public boolean verifyWebhookSignature(String payload, String signature) {
        try {
            String expectedSignature = calculateHmacSha256(payload, webhookSecret);
            boolean isValid = expectedSignature.equals(signature);
            
            if (isValid) {
                log.info("Webhook signature verified successfully");
            } else {
                log.warn("Invalid webhook signature");
            }
            
            return isValid;
            
        } catch (Exception e) {
            log.error("Error verifying webhook signature", e);
            return false;
        }
    }

    /**
     * Capture payment after verification
     */
    public Payment capturePayment(String orderId, String paymentId, String signature) {
        log.info("Capturing payment: orderId={}, paymentId={}", orderId, paymentId);

        // Find payment by order ID
        Payment payment = paymentRepository.findByRazorpayOrderId(orderId)
                .orElseThrow(() -> new BusinessException("Payment not found for order: " + orderId));

        // Verify signature
        if (!verifyPaymentSignature(orderId, paymentId, signature)) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setErrorCode("SIGNATURE_VERIFICATION_FAILED");
            payment.setErrorDescription("Payment signature verification failed");
            paymentRepository.save(payment);
            
            throw new BusinessException("Payment signature verification failed");
        }

        // Update payment
        payment.setRazorpayPaymentId(paymentId);
        payment.setRazorpaySignature(signature);
        payment.setStatus(PaymentStatus.CAPTURED);
        payment.setPaidAt(LocalDateTime.now());

        paymentRepository.save(payment);

        log.info("Payment captured successfully: {}", paymentId);
        return payment;
    }

    /**
     * Create subscription
     */
    public Map<String, Object> createSubscription(Long userId, SubscriptionPlan plan, String userEmail, String userContact) {
        log.info("Creating subscription for user: {}, plan: {}", userId, plan);

        try {
            // In production, create actual Razorpay subscription using Razorpay SDK
            String subscriptionId = "sub_" + generateRandomId();

            // Create initial payment order
            Map<String, Object> orderDetails = createOrder(userId, plan.getPrice(), plan, userEmail, userContact);
            orderDetails.put("subscriptionId", subscriptionId);
            orderDetails.put("planType", "subscription");

            // Store subscription ID in payment
            Payment payment = paymentRepository.findByRazorpayOrderId((String) orderDetails.get("orderId"))
                    .orElseThrow(() -> new BusinessException("Payment not found"));
            
            payment.setRazorpaySubscriptionId(subscriptionId);
            paymentRepository.save(payment);

            log.info("Subscription created successfully: {}", subscriptionId);
            return orderDetails;

        } catch (Exception e) {
            log.error("Error creating subscription", e);
            throw new BusinessException("Failed to create subscription: " + e.getMessage());
        }
    }

    /**
     * Cancel subscription
     */
    public void cancelSubscription(String subscriptionId) {
        log.info("Cancelling subscription: {}", subscriptionId);
        
        // In production, call Razorpay API to cancel subscription
        // For now, just log
        
        log.info("Subscription cancelled: {}", subscriptionId);
    }

    /**
     * Refund payment
     */
    public void refundPayment(String paymentId, BigDecimal amount) {
        log.info("Initiating refund for payment: {}, amount: {}", paymentId, amount);

        Payment payment = paymentRepository.findByRazorpayPaymentId(paymentId)
                .orElseThrow(() -> new BusinessException("Payment not found: " + paymentId));

        if (payment.getStatus() != PaymentStatus.CAPTURED) {
            throw new BusinessException("Cannot refund payment that is not captured");
        }

        // In production, call Razorpay refund API
        
        payment.setStatus(PaymentStatus.REFUNDED);
        payment.setRefundedAt(LocalDateTime.now());
        paymentRepository.save(payment);

        log.info("Payment refunded successfully: {}", paymentId);
    }

    /**
     * Get payment details
     */
    public Payment getPaymentByOrderId(String orderId) {
        return paymentRepository.findByRazorpayOrderId(orderId)
                .orElseThrow(() -> new BusinessException("Payment not found for order: " + orderId));
    }

    /**
     * Get user's payment history
     */
    public java.util.List<Payment> getUserPayments(Long userId) {
        return paymentRepository.findByUserId(userId);
    }

    /**
     * Calculate HMAC SHA256 signature
     */
    private String calculateHmacSha256(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hmac = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hmac);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Error calculating HMAC SHA256", e);
        }
    }

    /**
     * Generate random ID (placeholder - use UUID in production)
     */
    private String generateRandomId() {
        return java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 14);
    }

    /**
     * Get Razorpay key ID (for frontend)
     */
    public String getKeyId() {
        return razorpayKeyId;
    }
}

