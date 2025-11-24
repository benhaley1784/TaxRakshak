package com.tax.rakshak.ais;

/**
 * Enum for VDA (Virtual Digital Assets) types
 * New for 2025-26 schema
 */
public enum VdaType {
    CRYPTOCURRENCY("Cryptocurrency"),
    NFT("Non-Fungible Token (NFT)"),
    OTHER_VDA("Other Virtual Digital Assets");

    private final String description;

    VdaType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

