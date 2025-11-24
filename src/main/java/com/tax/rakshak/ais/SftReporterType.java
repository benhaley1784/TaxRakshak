package com.tax.rakshak.ais;

/**
 * Enum for SFT reporter types
 */
public enum SftReporterType {
    BANK("Bank"),
    MUTUAL_FUND("Mutual Fund"),
    CREDIT_CARD("Credit Card Company"),
    DEMAT("Demat Account/Stock Broker"),
    LIFE_INSURANCE("Life Insurance Company"),
    POST_OFFICE("Post Office"),
    REGISTRAR("Property Registrar"),
    GOVERNMENT("Government Entity"),
    OTHER("Other");

    private final String description;

    SftReporterType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

