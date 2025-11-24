package com.tax.rakshak.ais;

/**
 * Enum for TDS section codes
 */
public enum TdsSection {
    
    // Salary
    SEC_192("192 - Salary"),
    
    // Interest
    SEC_193("193 - Interest on Securities"),
    SEC_194A("194A - Interest other than securities"),
    
    // Dividends
    SEC_194("194 - Dividends"),
    
    // Professional/Technical Services
    SEC_194J("194J - Professional/Technical Services"),
    SEC_194C("194C - Contractor Payments"),
    
    // Rent
    SEC_194I("194I - Rent"),
    SEC_194IB("194IB - Rent by Individual/HUF"),
    
    // Commission
    SEC_194H("194H - Commission/Brokerage"),
    
    // Insurance
    SEC_194D("194D - Insurance Commission"),
    
    // Capital Gains
    SEC_194IA("194IA - Sale of Immovable Property"),
    
    // Others
    SEC_194B("194B - Lottery/Gambling"),
    SEC_194BB("194BB - Horse Racing"),
    SEC_194DA("194DA - Life Insurance Maturity"),
    SEC_194K("194K - Dividend/Income from Mutual Funds"),
    SEC_194LA("194LA - Compensation for Land Acquisition"),
    SEC_194LBA("194LBA - Business Trust Income"),
    SEC_194LBB("194LBB - Investment Fund Income"),
    SEC_194LC("194LC - Foreign Institutional Investors"),
    SEC_194LD("194LD - FII Income from Securities"),
    SEC_194M("194M - Contractual Payments by Individuals/HUF"),
    SEC_194N("194N - Cash Withdrawal"),
    SEC_194O("194O - E-commerce Operator"),
    SEC_194P("194P - Senior Citizen Interest"),
    SEC_194Q("194Q - Purchase of Goods"),
    SEC_194R("194R - Benefits/Perquisites"),
    SEC_194S("194S - Cryptocurrency/VDA Transfer"), // New for 2025-26
    
    // TCS (Tax Collected at Source)
    SEC_206C("206C - TCS on Sale of Goods"),
    SEC_206C_1H("206C(1H) - TCS on Foreign Remittance"),
    
    OTHER("Other");

    private final String description;

    TdsSection(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public static TdsSection fromCode(String code) {
        if (code == null) return OTHER;
        String normalized = code.trim().toUpperCase().replaceAll("[^0-9A-Z]", "");
        
        try {
            return TdsSection.valueOf("SEC_" + normalized);
        } catch (IllegalArgumentException e) {
            return OTHER;
        }
    }
}

