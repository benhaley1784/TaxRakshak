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
 * Entity for storing user subscriptions
 */
@Entity
@Table(name = "subscriptions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Subscription extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    // Razorpay subscription ID
    @Column(unique = true)
    private String razorpaySubscriptionId;

    @Column
    @Enumerated(EnumType.STRING)
    private SubscriptionPlan plan;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private SubscriptionStatus status;

    @Column(precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(length = 3)
    private String currency;

    // Subscription period
    @Column
    private LocalDateTime startDate;

    @Column
    private LocalDateTime endDate;

    @Column
    private LocalDateTime nextBillingDate;

    // Counts
    @Column
    private Integer totalPayments;

    @Column
    private Integer successfulPayments;

    @Column
    private Integer failedPayments;

    // Cancellation
    @Column
    private LocalDateTime cancelledAt;

    @Column(columnDefinition = "TEXT")
    private String cancellationReason;

    @Column
    private Boolean autoRenew;

    public enum SubscriptionStatus {
        CREATED,
        ACTIVE,
        PAUSED,
        CANCELLED,
        EXPIRED,
        HALTED  // Halted due to failed payments
    }
}

