package com.tax.rakshak.payment;

import com.tax.rakshak.audit.Auditable;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity for storing payment transactions
 */
@Entity
@Table(name = "payments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Payment extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    // Razorpay IDs
    @Column(unique = true, nullable = false)
    private String razorpayOrderId;

    @Column(unique = true)
    private String razorpayPaymentId;

    @Column
    private String razorpaySignature;

    @Column
    private String razorpaySubscriptionId;

    // Payment details
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PaymentType paymentType;

    @Column
    @Enumerated(EnumType.STRING)
    private SubscriptionPlan subscriptionPlan;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(length = 3, nullable = false)
    private String currency;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    // Additional details
    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column
    private String paymentMethod; // card, upi, netbanking, etc.

    @Column
    private String email;

    @Column
    private String contact;

    // Timestamps
    @Column
    private LocalDateTime paidAt;

    @Column
    private LocalDateTime refundedAt;

    // Error details
    @Column(columnDefinition = "TEXT")
    private String errorCode;

    @Column(columnDefinition = "TEXT")
    private String errorDescription;

    // Webhook verification
    @Column
    private Boolean webhookVerified;

    @Column
    private LocalDateTime webhookReceivedAt;
}

