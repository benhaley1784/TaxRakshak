package com.tax.rakshak.ais;

/**
 * Enum for SFT transaction types
 */
public enum SftTransactionType {
    
    // Bank
    CASH_DEPOSIT("Cash Deposit"),
    CASH_WITHDRAWAL("Cash Withdrawal"),
    CURRENT_ACCOUNT_BALANCE("Current Account Balance"),
    CREDIT_CARD_PAYMENT("Credit Card Payment"),
    
    // Investments
    MUTUAL_FUND_PURCHASE("Mutual Fund Purchase"),
    MUTUAL_FUND_REDEMPTION("Mutual Fund Redemption"),
    SHARE_PURCHASE("Share Purchase"),
    SHARE_SALE("Share Sale"),
    BOND_PURCHASE("Bond Purchase"),
    BOND_SALE("Bond Sale"),
    
    // Property
    PROPERTY_PURCHASE("Property Purchase"),
    PROPERTY_SALE("Property Sale"),
    
    // Foreign
    FOREIGN_REMITTANCE("Foreign Remittance"),
    FOREIGN_CURRENCY_PURCHASE("Foreign Currency Purchase"),
    
    // Others
    LIFE_INSURANCE_PREMIUM("Life Insurance Premium"),
    TIME_DEPOSIT("Time Deposit/FD"),
    LOAN_DISBURSEMENT("Loan Disbursement"),
    LOAN_REPAYMENT("Loan Repayment"),
    CREDIT_CARD_SPENDING("Credit Card Annual Spending"),
    
    OTHER("Other");

    private final String description;

    SftTransactionType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

