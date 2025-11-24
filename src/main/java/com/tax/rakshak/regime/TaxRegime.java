package com.tax.rakshak.regime;

/**
 * Enum for Indian tax regimes
 */
public enum TaxRegime {
    OLD_REGIME("Old Regime (with deductions)"),
    NEW_REGIME("New Regime (lower rates, no deductions)");

    private final String description;

    TaxRegime(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

