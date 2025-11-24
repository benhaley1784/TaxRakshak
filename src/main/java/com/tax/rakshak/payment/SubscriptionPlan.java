package com.tax.rakshak.payment;

import java.math.BigDecimal;

/**
 * Subscription plans
 */
public enum SubscriptionPlan {
    FREE("Free Plan", new BigDecimal("0"), 0, "Basic features"),
    MONTHLY("Premium Monthly", new BigDecimal("499"), 30, "Full features for 1 month"),
    QUARTERLY("Premium Quarterly", new BigDecimal("1299"), 90, "Full features for 3 months (Save 13%)"),
    YEARLY("Premium Yearly", new BigDecimal("3999"), 365, "Full features for 1 year (Save 33%)"),
    LIFETIME("Lifetime Premium", new BigDecimal("9999"), 36500, "Lifetime access");

    private final String displayName;
    private final BigDecimal price;
    private final int durationDays;
    private final String description;

    SubscriptionPlan(String displayName, BigDecimal price, int durationDays, String description) {
        this.displayName = displayName;
        this.price = price;
        this.durationDays = durationDays;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getDurationDays() {
        return durationDays;
    }

    public String getDescription() {
        return description;
    }
}

