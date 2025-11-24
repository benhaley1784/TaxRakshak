package com.tax.rakshak.payment.dto;

import com.tax.rakshak.payment.Subscription;
import com.tax.rakshak.payment.SubscriptionPlan;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for subscription response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionResponse {

    private Long id;
    private SubscriptionPlan plan;
    private Subscription.SubscriptionStatus status;
    private BigDecimal amount;
    private String currency;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime nextBillingDate;
    private Boolean autoRenew;
    private Integer daysRemaining;

    public static SubscriptionResponse fromEntity(Subscription subscription) {
        int daysRemaining = 0;
        if (subscription.getEndDate() != null) {
            daysRemaining = (int) java.time.temporal.ChronoUnit.DAYS.between(
                    LocalDateTime.now(), subscription.getEndDate());
        }

        return SubscriptionResponse.builder()
                .id(subscription.getId())
                .plan(subscription.getPlan())
                .status(subscription.getStatus())
                .amount(subscription.getAmount())
                .currency(subscription.getCurrency())
                .startDate(subscription.getStartDate())
                .endDate(subscription.getEndDate())
                .nextBillingDate(subscription.getNextBillingDate())
                .autoRenew(subscription.getAutoRenew())
                .daysRemaining(Math.max(0, daysRemaining))
                .build();
    }
}

