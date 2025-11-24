package com.tax.rakshak.othersources.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Complete result for income from other sources
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OtherSourcesResult {

    // Interest income
    private BigDecimal totalInterestIncome;
    private BigDecimal savingsAccountInterest;
    private BigDecimal fdInterest;
    private BigDecimal deduction80TTA;         // ₹10,000 for <60 years
    private BigDecimal deduction80TTB;         // ₹50,000 for >=60 years
    private BigDecimal netInterestIncome;
    
    // Rental income (House Property)
    private BigDecimal grossAnnualValue;
    private BigDecimal municipalTaxes;
    private BigDecimal netAnnualValue;
    private BigDecimal standardDeduction;      // 30% of NAV
    private BigDecimal interestOnHomeLoan;
    private BigDecimal netRentalIncome;        // Can be negative
    
    // Freelance income
    private BigDecimal freelanceReceipts;
    private Boolean usedPresumptiveTaxation;
    private BigDecimal presumptiveIncome;
    private BigDecimal actualIncome;           // If not using presumptive
    private BigDecimal netFreelanceIncome;
    
    // Lottery/Winnings (taxed separately @ 30%)
    private BigDecimal totalWinnings;
    private BigDecimal winningExpenses;
    private BigDecimal netWinnings;
    private BigDecimal taxOnWinnings;          // Flat 30%
    
    // Dividend income
    private BigDecimal totalDividends;
    
    // Gifts (taxable portion only)
    private BigDecimal totalGifts;
    private BigDecimal exemptGifts;
    private BigDecimal taxableGifts;
    
    // Family pension
    private BigDecimal familyPension;
    private BigDecimal familyPensionDeduction; // 1/3rd or ₹15,000
    private BigDecimal netFamilyPension;
    
    // Other income
    private BigDecimal directorFees;
    private BigDecimal miscellaneousIncome;
    
    // Agricultural income (exempt but shown for rate purposes)
    private BigDecimal agriculturalIncome;
    
    // TDS summary
    private BigDecimal totalTdsDeducted;
    
    // Total
    private BigDecimal totalOtherSourcesIncome;
    private BigDecimal totalTaxableIncome;     // Excluding agricultural
    
    // Breakdown by category
    private List<CategoryBreakdown> categoryBreakdowns;
    
    // Recommendations
    private List<String> recommendations;
    private List<String> warnings;
    
    /**
     * Category-wise breakdown
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryBreakdown {
        private String category;
        private BigDecimal grossIncome;
        private BigDecimal deductions;
        private BigDecimal netIncome;
        private BigDecimal tds;
        private String taxTreatment;
    }
}

