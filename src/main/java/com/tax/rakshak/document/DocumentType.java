package com.tax.rakshak.document;

/**
 * Enum for document types
 */
public enum DocumentType {
    FORM16("Form 16 - Salary Certificate"),
    FORM16A("Form 16A - TDS Certificate"),
    FORM26AS("Form 26AS - Tax Credit Statement"),
    PAYSLIP("Salary Payslip"),
    AIS("Annual Information Statement"),
    TIS("Tax Information Statement"),
    CAPITAL_GAINS_EXCEL("Capital Gains Excel Sheet"),
    CAPITAL_GAINS_STATEMENT("Capital Gains Statement"),
    RENT_RECEIPT("House Rent Receipt"),
    HOME_LOAN_CERTIFICATE("Home Loan Interest Certificate"),
    MEDICAL_BILLS("Medical Bills"),
    DONATION_RECEIPT("Donation Receipt (80G)"),
    EDUCATION_LOAN_CERTIFICATE("Education Loan Interest Certificate"),
    LIC_PREMIUM_RECEIPT("LIC/Insurance Premium Receipt"),
    PPF_STATEMENT("PPF Account Statement"),
    NSC_CERTIFICATE("NSC Investment Certificate"),
    TAX_SAVING_FD("Tax Saving Fixed Deposit Receipt"),
    ELSS_STATEMENT("ELSS Mutual Fund Statement"),
    PAN_CARD("PAN Card"),
    AADHAR_CARD("Aadhaar Card"),
    BANK_STATEMENT("Bank Account Statement"),
    ITR_ACKNOWLEDGEMENT("ITR Filing Acknowledgement"),
    OTHER("Other Document");

    private final String description;

    DocumentType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

