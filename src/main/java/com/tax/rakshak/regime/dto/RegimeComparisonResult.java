package com.tax.rakshak.regime.dto;

import com.tax.rakshak.regime.TaxRegime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Side-by-side comparison of both tax regimes
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegimeComparisonResult {

    private String financialYear;
    
    // Results for both regimes
    private TaxCalculationResult oldRegimeResult;
    private TaxCalculationResult newRegimeResult;

    // Comparison summary
    private TaxRegime recommendedRegime;
    private BigDecimal savings;
    private BigDecimal savingsPercentage;
    
    // Detailed explanation
    private String recommendation;
    private List<String> reasons;
    private List<String> considerations;

    // Key differences
    private BigDecimal taxDifference;
    private BigDecimal deductionsBenefit;
    
    // Break-even analysis
    private BigDecimal breakEvenDeductions;
    private String breakEvenAnalysis;

    /**
     * Is old regime better?
     */
    public boolean isOldRegimeBetter() {
        return TaxRegime.OLD_REGIME.equals(recommendedRegime);
    }

    /**
     * Is new regime better?
     */
    public boolean isNewRegimeBetter() {
        return TaxRegime.NEW_REGIME.equals(recommendedRegime);
    }

    /**
     * Get savings in recommended regime
     */
    public BigDecimal getSavingsInRecommendedRegime() {
        if (isOldRegimeBetter()) {
            return newRegimeResult.getFinalTaxLiability()
                    .subtract(oldRegimeResult.getFinalTaxLiability());
        } else {
            return oldRegimeResult.getFinalTaxLiability()
                    .subtract(newRegimeResult.getFinalTaxLiability());
        }
    }

    /**
     * Get monthly savings
     */
    public BigDecimal getMonthlySavings() {
        return savings.divide(new BigDecimal("12"), 2, java.math.RoundingMode.HALF_UP);
    }
}

