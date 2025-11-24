package com.tax.rakshak.payment.dto;


import com.tax.rakshak.payment.SubscriptionPlan;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
/**
 * @author Suresh Kumar Mendu 23/11/2025
 */
/**
 * DTO for subscription plan response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlanResponse {
  private String id;
  private String name;
  private BigDecimal price;
  private Integer duration;
  private String description;

  public static PlanResponse fromPlan(SubscriptionPlan plan) {
    return PlanResponse.builder()
      .id(plan.name())
      .name(plan.getDisplayName())
      .price(plan.getPrice())
      .duration(plan.getDurationDays())
      .description(plan.getDescription())
      .build();
  }
}
