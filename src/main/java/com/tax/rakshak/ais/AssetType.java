package com.tax.rakshak.ais;

/**
 * Enum for Asset types
 */
public enum AssetType {
    EQUITY("Equity Shares"),
    MUTUAL_FUND_EQUITY("Equity Mutual Fund"),
    MUTUAL_FUND_DEBT("Debt Mutual Fund"),
    MUTUAL_FUND_HYBRID("Hybrid Mutual Fund"),
    PROPERTY_LAND("Land"),
    PROPERTY_BUILDING("Building/House"),
    GOLD("Gold"),
    SILVER("Silver"),
    BONDS("Bonds/Debentures"),
    VDA_CRYPTO("Cryptocurrency"), // New for 2025-26
    VDA_NFT("NFT"), // New for 2025-26
    OTHER("Other");

    private final String description;

    AssetType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

