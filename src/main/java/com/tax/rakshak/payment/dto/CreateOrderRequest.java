package com.tax.rakshak.payment.dto;

import com.tax.rakshak.payment.SubscriptionPlan;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for creating payment order
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {

    @NotNull(message = "Amount is required")
    private BigDecimal amount;

    private SubscriptionPlan plan;  // null for one-time payment

    private String email;
    private String contact;
}

