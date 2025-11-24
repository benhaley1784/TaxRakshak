package com.tax.rakshak.payment.dto;

import com.tax.rakshak.payment.Payment;
import com.tax.rakshak.payment.PaymentStatus;
import com.tax.rakshak.payment.PaymentType;
import com.tax.rakshak.payment.SubscriptionPlan;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for payment response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    private Long id;
    private String razorpayOrderId;
    private String razorpayPaymentId;
    private PaymentType paymentType;
    private SubscriptionPlan subscriptionPlan;
    private BigDecimal amount;
    private String currency;
    private PaymentStatus status;
    private String description;
    private String paymentMethod;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;

    public static PaymentResponse fromEntity(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .razorpayOrderId(payment.getRazorpayOrderId())
                .razorpayPaymentId(payment.getRazorpayPaymentId())
                .paymentType(payment.getPaymentType())
                .subscriptionPlan(payment.getSubscriptionPlan())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .status(payment.getStatus())
                .description(payment.getDescription())
                .paymentMethod(payment.getPaymentMethod())
                .paidAt(payment.getPaidAt())
                .createdAt(payment.getCreatedDate())
                .build();
    }
}

