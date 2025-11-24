package com.tax.rakshak.ais;

/**
 * Enum for Interest source types
 */
public enum InterestSourceType {
    SAVINGS_ACCOUNT("Savings Bank Account"),
    FIXED_DEPOSIT("Fixed Deposit"),
    RECURRING_DEPOSIT("Recurring Deposit"),
    BONDS("Bonds/Debentures"),
    POST_OFFICE("Post Office"),
    COMPANY_DEPOSIT("Company Fixed Deposit"),
    COOPERATIVE_BANK("Cooperative Bank"),
    DEBT_MUTUAL_FUND("Debt Mutual Fund"),
    OTHER("Other");

    private final String description;

    InterestSourceType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

