package com.tax.rakshak.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Investment tracking for current financial year
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvestmentTracker {

    private String userId;
    private String financialYear;
    private java.time.LocalDateTime lastUpdated;
    
    // 80C tracking
    private Section80CTracker section80C;
    
    // Other sections
    private BigDecimal section80CCD1B;  // NPS additional
    private BigDecimal section80D;      // Health insurance
    private BigDecimal section80E;      // Education loan interest
    private BigDecimal section80G;      // Donations
    
    // Total
    private BigDecimal totalTaxSavingInvestments;
    private BigDecimal estimatedTaxSaving;
    
    // Transactions
    private List<BankTransaction> transactions;
    
    // Recommendations
    private List<String> recommendations;
    private List<String> upcomingReminders;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Section80CTracker {
        private BigDecimal totalInvested;
        private BigDecimal limit;
        private BigDecimal remaining;
        private BigDecimal utilizationPercentage;
        
        // Breakdown by category
        private BigDecimal ppf;
        private BigDecimal epf;
        private BigDecimal elss;
        private BigDecimal lic;
        private BigDecimal nsc;
        private BigDecimal fixedDeposit;
        private BigDecimal tuitionFee;
        private BigDecimal homeLoanPrincipal;
        private BigDecimal others;
    }
}

