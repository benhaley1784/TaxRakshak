package com.tax.rakshak.regime.dto;

import com.tax.rakshak.regime.TaxRegime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Result of tax calculation for a single regime
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaxCalculationResult {

    private TaxRegime regime;
    private String financialYear;

    // Income components
    private BigDecimal grossSalary;
    private BigDecimal totalExemptions;
    private BigDecimal standardDeduction;
    private BigDecimal professionalTax;
    private BigDecimal netSalary;

    // Deductions (only for old regime)
    private BigDecimal totalDeductions;
    private List<DeductionBreakdown> deductionBreakdown;

    // Taxable income
    private BigDecimal taxableIncome;

    // Tax calculation breakdown
    private List<TaxSlabBreakdown> taxSlabBreakdown;
    private BigDecimal baseTax;
    private BigDecimal surcharge;
    private BigDecimal healthEducationCess;
    private BigDecimal totalTaxLiability;

    // Rebate
    private BigDecimal rebateU87A;
    private BigDecimal finalTaxLiability;

    // Monthly and effective rates
    private BigDecimal monthlyTaxLiability;
    private BigDecimal effectiveTaxRate;

    /**
     * Deduction breakdown
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeductionBreakdown {
        private String section;
        private String description;
        private BigDecimal amount;
        private BigDecimal limit;
    }

    /**
     * Tax slab breakdown
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TaxSlabBreakdown {
        private String slab;
        private BigDecimal incomeInSlab;
        private BigDecimal taxRate;
        private BigDecimal taxAmount;
    }
}

