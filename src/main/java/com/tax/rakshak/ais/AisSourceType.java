package com.tax.rakshak.ais;

/**
 * Enum for AIS source type
 */
public enum AisSourceType {
    JSON("JSON downloaded from IT portal"),
    PDF("PDF downloaded from IT portal"),
    MANUAL("Manually entered");

    private final String description;

    AisSourceType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

