package com.tax.rakshak.ais;

/**
 * Enum for Dividend source types
 */
public enum DividendSourceType {
    EQUITY_SHARES("Equity Shares"),
    MUTUAL_FUND("Mutual Fund"),
    BONDS("Bonds"),
    PREFERENCE_SHARES("Preference Shares"),
    REIT("Real Estate Investment Trust"),
    INVIT("Infrastructure Investment Trust"),
    OTHER("Other");

    private final String description;

    DividendSourceType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

