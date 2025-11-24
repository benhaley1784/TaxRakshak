package com.tax.rakshak.ais;

/**
 * Enum for TCS section codes
 */
public enum TcsSection {
    
    SEC_206C_1_("206C(1) - Sale of Goods"),
    SEC_206C_1F("206C(1F) - Minerals/Minerals Products"),
    SEC_206C_1G("206C(1G) - Bullion/Jewelry"),
    SEC_206C_1H("206C(1H) - Foreign Remittance/Travel"),
    SEC_206C_1I("206C(1I) - Motor Vehicle Sale"),
    SEC_206C_1J("206C(1J) - Property Sale by Builder"),
    
    OTHER("Other");

    private final String description;

    TcsSection(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public static TcsSection fromCode(String code) {
        if (code == null) return OTHER;
        String normalized = code.trim().toUpperCase().replaceAll("[^0-9A-Z]", "");
        
        try {
            return TcsSection.valueOf("SEC_" + normalized);
        } catch (IllegalArgumentException e) {
            return OTHER;
        }
    }
}

