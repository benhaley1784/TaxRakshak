package com.tax.rakshak.payment;

import com.tax.rakshak.aspect.RateLimited;
import com.tax.rakshak.common.response.BaseResponse;
import com.tax.rakshak.payment.dto.CreateOrderRequest;
import com.tax.rakshak.payment.dto.PaymentResponse;
import com.tax.rakshak.payment.dto.PlanResponse;
import com.tax.rakshak.payment.dto.SubscriptionResponse;
import com.tax.rakshak.payment.dto.VerifyPaymentRequest;
import com.tax.rakshak.user.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * REST API for Payment Integration
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

  private final RazorpayService razorpayService;
  private final PaymentService paymentService;

  /**
   * Get available subscription plans
   * GET /api/v1/payments/plans
   */
  /**
   * Get available subscription plans GET /api/v1/payments/plans
   */
  @GetMapping("/plans")
  @RateLimited(name = "basic")
  public BaseResponse<List<PlanResponse>> getPlans() {
    List<PlanResponse> plans = Arrays.stream(SubscriptionPlan.values())
      .filter(plan -> plan != SubscriptionPlan.FREE)
      .map(PlanResponse::fromPlan)
      .collect(Collectors.toList());

    return BaseResponse.success(plans, "Subscription plans retrieved");
  }

  /**
   * Create payment order POST /api/v1/payments/create-order
   */
  @PostMapping("/create-order")
  @PreAuthorize("hasRole('USER')")
  @RateLimited(name = "basic")
  public BaseResponse<Map<String, Object>> createOrder(
    @RequestBody @Valid CreateOrderRequest request,
    Authentication authentication) {

    log.info("Creating payment order for user: {}", authentication.getName());

    User user = (User) authentication.getPrincipal();

    Map<String, Object> orderDetails = razorpayService.createOrder(
      user.getId(),
      request.getAmount(),
      request.getPlan(),
      request.getEmail() != null ? request.getEmail() : user.getEmail(),
      request.getContact() != null ? request.getContact() : user.getPhone()
    );

    return BaseResponse.success(orderDetails, "Payment order created successfully");
  }

  /**
   * Verify and capture payment POST /api/v1/payments/verify
   */
  @PostMapping("/verify")
  @PreAuthorize("hasRole('USER')")
  @RateLimited(name = "basic")
  public BaseResponse<PaymentResponse> verifyPayment(
    @RequestBody @Valid VerifyPaymentRequest request,
    Authentication authentication) {

    log.info("Verifying payment for user: {}", authentication.getName());

    try {
      Payment payment = razorpayService.capturePayment(
        request.getRazorpayOrderId(),
        request.getRazorpayPaymentId(),
        request.getRazorpaySignature()
      );

      // Process payment and upgrade user
      paymentService.processSuccessfulPayment(payment);

      PaymentResponse response = PaymentResponse.fromEntity(payment);

      return BaseResponse.success(response,
        "✅ Payment successful! You've been upgraded to PREMIUM.");

    } catch (Exception e) {
      log.error("Payment verification failed", e);
      return BaseResponse.error("Payment verification failed",
        new BaseResponse.ErrorDetails("PAYMENT_VERIFICATION_FAILED", e.getMessage(), null));
    }
  }

  /**
   * Create subscription POST /api/v1/payments/subscribe
   */
  @PostMapping("/subscribe")
  @PreAuthorize("hasRole('USER')")
  @RateLimited(name = "basic")
  public BaseResponse<Map<String, Object>> createSubscription(
    @RequestBody @Valid CreateOrderRequest request,
    Authentication authentication) {

    log.info("Creating subscription for user: {}, plan: {}",
      authentication.getName(), request.getPlan());

    if (request.getPlan() == null) {
      return BaseResponse.error("Subscription plan is required",
        new BaseResponse.ErrorDetails("PLAN_REQUIRED", "Please select a subscription plan", null));
    }

    User user = (User) authentication.getPrincipal();

    Map<String, Object> subscriptionDetails = razorpayService.createSubscription(
      user.getId(),
      request.getPlan(),
      request.getEmail() != null ? request.getEmail() : user.getEmail(),
      request.getContact() != null ? request.getContact() : user.getPhone()
    );

    return BaseResponse.success(subscriptionDetails, "Subscription created successfully");
  }

  /**
   * Get user's payment history GET /api/v1/payments/history
   */
  @GetMapping("/history")
  @PreAuthorize("hasRole('USER')")
  @RateLimited(name = "basic")
  public BaseResponse<List<PaymentResponse>> getPaymentHistory(Authentication authentication) {

    User user = (User) authentication.getPrincipal();
    List<Payment> payments = razorpayService.getUserPayments(user.getId());

    List<PaymentResponse> response = payments.stream()
      .map(PaymentResponse::fromEntity)
      .collect(Collectors.toList());

    return BaseResponse.success(response, "Payment history retrieved");
  }

  /**
   * Get user's subscription GET /api/v1/payments/subscription
   */
  @GetMapping("/subscription")
  @PreAuthorize("hasRole('USER')")
  @RateLimited(name = "basic")
  public BaseResponse<SubscriptionResponse> getSubscription(Authentication authentication) {

    User user = (User) authentication.getPrincipal();
    Subscription subscription = paymentService.getUserSubscription(user.getId());

    if (subscription == null) {
      return BaseResponse.error("No active subscription found",
        new BaseResponse.ErrorDetails("NO_SUBSCRIPTION", "User has no subscription", null));
    }

    SubscriptionResponse response = SubscriptionResponse.fromEntity(subscription);
    return BaseResponse.success(response, "Subscription details retrieved");
  }

  /**
   * Cancel subscription POST /api/v1/payments/subscription/cancel
   */
  @PostMapping("/subscription/cancel")
  @PreAuthorize("hasRole('USER')")
  @RateLimited(name = "basic")
  public BaseResponse<Void> cancelSubscription(
    @RequestParam(required = false) String reason,
    Authentication authentication) {

    log.info("Cancelling subscription for user: {}", authentication.getName());

    User user = (User) authentication.getPrincipal();
    paymentService.cancelSubscription(user.getId(),
      reason != null ? reason : "User requested cancellation");

    return BaseResponse.success(null, "Subscription cancelled successfully");
  }

  /**
   * Get Razorpay key (for frontend) GET /api/v1/payments/config
   */
  @GetMapping("/config")
  @PreAuthorize("hasRole('USER')")
  public BaseResponse<Map<String, String>> getConfig() {
    return BaseResponse.success(
      Map.of("keyId", razorpayService.getKeyId()),
      "Razorpay configuration retrieved"
    );
  }
}

