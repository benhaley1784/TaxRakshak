package com.tax.rakshak.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Parsed bank transaction from SMS/Email
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankTransaction {

    private String transactionId;
    private LocalDateTime transactionDate;
    private TransactionType type;
    
    // Amount
    private BigDecimal amount;
    private String currency;
    
    // Account details
    private String accountNumber;
    private String bankName;
    
    // Transaction details
    private String description;
    private String beneficiary;
    private String upiId;
    private String referenceNumber;
    
    // Categorization
    private InvestmentCategory category;
    private TaxSection taxSection;
    private Boolean taxSaving;
    private BigDecimal taxSavingAmount;
    
    // Source
    private String sourceSms;
    private String sourceEmail;
    
    public enum TransactionType {
        DEBIT,
        CREDIT,
        UPI,
        NEFT,
        RTGS,
        IMPS,
        CHEQUE,
        ATM_WITHDRAWAL,
        ONLINE_PURCHASE,
        INVESTMENT
    }
    
    public enum InvestmentCategory {
        PPF("Public Provident Fund"),
        EPF("Employee Provident Fund"),
        NPS("National Pension System"),
        ELSS("Equity Linked Saving Scheme"),
        LIC("Life Insurance Premium"),
        HEALTH_INSURANCE("Health Insurance Premium"),
        HOME_LOAN("Home Loan Principal"),
        EDUCATION_LOAN("Education Loan Interest"),
        FIXED_DEPOSIT("Tax Saving Fixed Deposit"),
        NSC("National Savings Certificate"),
        SUKANYA_SAMRIDDHI("Sukanya Samriddhi Account"),
        SENIOR_CITIZEN_SAVINGS("Senior Citizen Savings Scheme"),
        TUITION_FEE("Children Tuition Fee"),
        HOUSING_LOAN_PRINCIPAL("Housing Loan Principal Repayment"),
        STAMP_DUTY("Stamp Duty and Registration"),
        PENSION_FUND("Pension Fund"),
        MUTUAL_FUND("Mutual Fund SIP"),
        OTHER("Other Investment");

        private final String description;

        InvestmentCategory(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
    
    public enum TaxSection {
        SECTION_80C("80C", new BigDecimal("150000")),
        SECTION_80CCD_1B("80CCD(1B)", new BigDecimal("50000")),
        SECTION_80D("80D", new BigDecimal("25000")),
        SECTION_80D_SENIOR("80D (Senior)", new BigDecimal("50000")),
        SECTION_80E("80E", null),  // No limit
        SECTION_80G("80G", null),  // Varies
        SECTION_80TTA("80TTA", new BigDecimal("10000")),
        SECTION_80TTB("80TTB", new BigDecimal("50000")),
        SECTION_24("24(b)", new BigDecimal("200000")),
        NONE("None", null);

        private final String sectionName;
        private final BigDecimal maxLimit;

        TaxSection(String sectionName, BigDecimal maxLimit) {
            this.sectionName = sectionName;
            this.maxLimit = maxLimit;
        }

        public String getSectionName() {
            return sectionName;
        }

        public BigDecimal getMaxLimit() {
            return maxLimit;
        }
    }
}

