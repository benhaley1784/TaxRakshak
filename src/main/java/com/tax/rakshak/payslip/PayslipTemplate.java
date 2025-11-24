package com.tax.rakshak.payslip;

/**
 * Enum for supported payslip templates
 */
public enum PayslipTemplate {
    
    // Indian IT Companies
    TCS("Tata Consultancy Services"),
    INFOSYS("Infosys Limited"),
    WIPRO("Wipro Limited"),
    HCL("HCL Technologies"),
    TECH_MAHINDRA("Tech Mahindra"),
    COGNIZANT("Cognizant Technology Solutions"),
    
    // FAANG India
    GOOGLE_INDIA("Google India"),
    MICROSOFT_INDIA("Microsoft India"),
    AMAZON_INDIA("Amazon India"),
    META_INDIA("Meta India"),
    APPLE_INDIA("Apple India"),
    
    // Other Tech Companies
    ACCENTURE("Accenture"),
    IBM_INDIA("IBM India"),
    ORACLE_INDIA("Oracle India"),
    SALESFORCE_INDIA("Salesforce India"),
    
    // Indian Startups/Product Companies
    FLIPKART("Flipkart"),
    PAYTM("Paytm"),
    OLA("Ola"),
    SWIGGY("Swiggy"),
    ZOMATO("Zomato"),
    
    // Generic Templates
    STANDARD_INDIAN("Standard Indian Format"),
    STARTUP_GENERIC("Startup Generic Format"),
    UNKNOWN("Unknown Format");

    private final String displayName;

    PayslipTemplate(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

