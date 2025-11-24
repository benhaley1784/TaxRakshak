package com.tax.rakshak.ais;

/**
 * Enum for Capital Gain types
 */
public enum CapitalGainType {
    EQUITY_SALE("Equity/Shares Sale"),
    MUTUAL_FUND_SALE("Mutual Fund Sale"),
    PROPERTY_SALE("Property Sale"),
    GOLD_SALE("Gold/Precious Metals Sale"),
    BOND_SALE("Bond Sale"),
    DEBT_FUND_SALE("Debt Fund Sale"),
    VDA_SALE("Virtual Digital Assets Sale"), // New for 2025-26
    OTHER("Other");

    private final String description;

    CapitalGainType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

