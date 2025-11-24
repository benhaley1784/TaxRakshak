package com.tax.rakshak.ais;

/**
 * Enum for VDA transaction types
 * New for 2025-26 schema
 */
public enum VdaTransactionType {
    PURCHASE("Purchase"),
    SALE("Sale"),
    TRANSFER("Transfer"),
    GIFTED("Gifted"),
    RECEIVED("Received"),
    MINING("Mining"),
    STAKING_REWARD("Staking Reward"),
    AIRDROP("Airdrop"),
    OTHER("Other");

    private final String description;

    VdaTransactionType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

