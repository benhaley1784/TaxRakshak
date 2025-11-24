package com.tax.rakshak.deductions.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Complete result for all Chapter VI-A deductions
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChapterVIAResult {

    private String assessmentYear;

    // Total deductions
    private BigDecimal totalInvested;
    private BigDecimal totalDeductionsAllowed;
    private BigDecimal totalExceededAmount;

    // Individual section results
    private List<DeductionBreakdown> deductionBreakdowns;

    // Summary by category
    private BigDecimal section80CTotal;        // Max ₹1.5L
    private BigDecimal section80CCD1BTotal;    // Max ₹50K
    private BigDecimal section80CCD2Total;     // Max 10% of salary
    private BigDecimal section80DTotal;        // Max ₹25K/₹50K + ₹25K/₹50K
    private BigDecimal section80ETotal;        // No limit
    private BigDecimal section80GTotal;        // Varies
    private BigDecimal section80TTATotal;      // Max ₹10K
    private BigDecimal section80TTBTotal;      // Max ₹50K
    private BigDecimal otherDeductionsTotal;

    // Insights
    private String summary;
    private List<String> recommendations;
    private List<String> warnings;

    /**
     * Individual deduction breakdown
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeductionBreakdown {
        private String section;
        private String description;
        private BigDecimal claimed;
        private BigDecimal allowed;
        private BigDecimal exceeded;
        private BigDecimal limit;
        private String explanation;
        private Boolean isFullyUtilized;
    }

    /**
     * Get total tax benefit (assuming 30% tax bracket)
     */
    public BigDecimal getEstimatedTaxSavings() {
        return totalDeductionsAllowed
                .multiply(new BigDecimal("30"))
                .divide(new BigDecimal("100"), 0, java.math.RoundingMode.HALF_UP);
    }

    /**
     * Get utilization percentage
     */
    public BigDecimal getUtilizationPercentage() {
        if (totalInvested.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return totalDeductionsAllowed
                .multiply(new BigDecimal("100"))
                .divide(totalInvested, 2, java.math.RoundingMode.HALF_UP);
    }
}

