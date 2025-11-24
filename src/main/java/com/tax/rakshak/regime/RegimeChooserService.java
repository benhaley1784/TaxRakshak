package com.tax.rakshak.regime;

import com.tax.rakshak.regime.dto.RegimeComparisonResult;
import com.tax.rakshak.regime.dto.TaxCalculationInput;
import com.tax.rakshak.regime.dto.TaxCalculationResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Service to compare old and new tax regimes and recommend the better option
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RegimeChooserService {

    private final TaxCalculator oldRegimeCalculator;
    private final TaxCalculator newRegimeCalculator;

    /**
     * Compare both regimes and recommend the better one
     */
    public RegimeComparisonResult compareRegimes(TaxCalculationInput input) {
        log.info("Comparing tax regimes for FY: {}, Gross Salary: {}", 
                input.getFinancialYear(), input.getGrossSalary());

        // Calculate tax under both regimes
        TaxCalculationResult oldRegimeResult = oldRegimeCalculator.calculate(input, TaxRegime.OLD_REGIME);
        TaxCalculationResult newRegimeResult = newRegimeCalculator.calculate(input, TaxRegime.NEW_REGIME);

        // Determine which is better
        TaxRegime recommendedRegime = determineRecommendedRegime(oldRegimeResult, newRegimeResult);
        
        // Calculate savings
        BigDecimal taxDifference = oldRegimeResult.getFinalTaxLiability()
                .subtract(newRegimeResult.getFinalTaxLiability()).abs();
        
        BigDecimal savings;
        if (recommendedRegime == TaxRegime.OLD_REGIME) {
            savings = newRegimeResult.getFinalTaxLiability()
                    .subtract(oldRegimeResult.getFinalTaxLiability());
        } else {
            savings = oldRegimeResult.getFinalTaxLiability()
                    .subtract(newRegimeResult.getFinalTaxLiability());
        }

        // Calculate savings percentage
        BigDecimal worstTax = oldRegimeResult.getFinalTaxLiability()
                .max(newRegimeResult.getFinalTaxLiability());
        BigDecimal savingsPercentage = BigDecimal.ZERO;
        if (worstTax.compareTo(BigDecimal.ZERO) > 0) {
            savingsPercentage = savings.divide(worstTax, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
        }

        // Generate recommendation text
        String recommendation = generateRecommendation(recommendedRegime, savings, input);
        List<String> reasons = generateReasons(recommendedRegime, oldRegimeResult, newRegimeResult, input);
        List<String> considerations = generateConsiderations(input);

        // Break-even analysis
        BigDecimal breakEvenDeductions = calculateBreakEvenDeductions(oldRegimeResult, newRegimeResult);
        String breakEvenAnalysis = generateBreakEvenAnalysis(breakEvenDeductions, input);

        // Deductions benefit
        BigDecimal deductionsBenefit = input.getTotalDeductions();

        RegimeComparisonResult result = RegimeComparisonResult.builder()
                .financialYear(input.getFinancialYear())
                .oldRegimeResult(oldRegimeResult)
                .newRegimeResult(newRegimeResult)
                .recommendedRegime(recommendedRegime)
                .savings(savings)
                .savingsPercentage(savingsPercentage)
                .recommendation(recommendation)
                .reasons(reasons)
                .considerations(considerations)
                .taxDifference(taxDifference)
                .deductionsBenefit(deductionsBenefit)
                .breakEvenDeductions(breakEvenDeductions)
                .breakEvenAnalysis(breakEvenAnalysis)
                .build();

        log.info("Regime comparison complete. Recommended: {}, Savings: ₹{}", 
                recommendedRegime, savings);

        return result;
    }

    /**
     * Determine which regime is better
     */
    private TaxRegime determineRecommendedRegime(TaxCalculationResult oldResult, 
                                                  TaxCalculationResult newResult) {
        BigDecimal oldTax = oldResult.getFinalTaxLiability();
        BigDecimal newTax = newResult.getFinalTaxLiability();

        if (oldTax.compareTo(newTax) < 0) {
            return TaxRegime.OLD_REGIME;
        } else if (newTax.compareTo(oldTax) < 0) {
            return TaxRegime.NEW_REGIME;
        } else {
            // If equal, prefer new regime (default)
            return TaxRegime.NEW_REGIME;
        }
    }

    /**
     * Generate recommendation text
     */
    private String generateRecommendation(TaxRegime regime, BigDecimal savings, 
                                          TaxCalculationInput input) {
        StringBuilder sb = new StringBuilder();

        if (regime == TaxRegime.OLD_REGIME) {
            sb.append("💡 **Old Regime Recommended**\n\n");
            sb.append(String.format("You should file under the **Old Regime** as it will save you **₹%s** ", 
                    formatAmount(savings)));
            sb.append(String.format("(₹%s per month).\n\n", formatAmount(savings.divide(new BigDecimal("12"), 0, RoundingMode.HALF_UP))));
            sb.append("Your deductions under Chapter VI-A (80C, 80D, etc.) totaling **₹")
               .append(formatAmount(input.getTotalDeductions()))
               .append("** provide significant tax benefits that outweigh the lower rates of the new regime.");
        } else {
            sb.append("💡 **New Regime Recommended**\n\n");
            sb.append(String.format("You should opt for the **New Regime** as it will save you **₹%s** ", 
                    formatAmount(savings)));
            sb.append(String.format("(₹%s per month).\n\n", formatAmount(savings.divide(new BigDecimal("12"), 0, RoundingMode.HALF_UP))));
            sb.append("The lower tax rates in the new regime more than compensate for the loss of deductions under Chapter VI-A. ");
            sb.append("This is especially beneficial since your current deductions are limited.");
        }

        return sb.toString();
    }

    /**
     * Generate reasons for recommendation
     */
    private List<String> generateReasons(TaxRegime regime, TaxCalculationResult oldResult, 
                                         TaxCalculationResult newResult, TaxCalculationInput input) {
        List<String> reasons = new ArrayList<>();

        if (regime == TaxRegime.OLD_REGIME) {
            reasons.add(String.format("Your total deductions (₹%s) provide tax savings of approximately ₹%s",
                    formatAmount(input.getTotalDeductions()),
                    formatAmount(newResult.getFinalTaxLiability().subtract(oldResult.getFinalTaxLiability()))));
            
            if (input.getDeduction80C() != null && input.getDeduction80C().compareTo(new BigDecimal("100000")) > 0) {
                reasons.add(String.format("You're maximizing 80C deduction (₹%s)", 
                        formatAmount(input.getDeduction80C())));
            }
            
            if (input.getDeduction80CCD1B() != null && input.getDeduction80CCD1B().compareTo(BigDecimal.ZERO) > 0) {
                reasons.add(String.format("Additional NPS benefit under 80CCD(1B) (₹%s)", 
                        formatAmount(input.getDeduction80CCD1B())));
            }
            
            if (input.getDeduction80D() != null && input.getDeduction80D().compareTo(BigDecimal.ZERO) > 0) {
                reasons.add(String.format("Health insurance premium deduction under 80D (₹%s)", 
                        formatAmount(input.getDeduction80D())));
            }
        } else {
            reasons.add(String.format("Lower tax slabs in new regime save ₹%s despite no deductions",
                    formatAmount(oldResult.getFinalTaxLiability().subtract(newResult.getFinalTaxLiability()))));
            
            reasons.add(String.format("Your deductions (₹%s) don't provide enough benefit to offset higher old regime rates",
                    formatAmount(input.getTotalDeductions())));
            
            if (input.getGrossSalary().compareTo(new BigDecimal("1500000")) > 0) {
                reasons.add("Higher income benefits more from new regime's slab structure");
            }
            
            reasons.add("Simpler tax filing with no need to maintain deduction proofs");
        }

        return reasons;
    }

    /**
     * Generate considerations
     */
    private List<String> generateConsiderations(TaxCalculationInput input) {
        List<String> considerations = new ArrayList<>();

        considerations.add("This recommendation is based on current income and deduction details");
        considerations.add("You can switch between regimes every year (if not a business/professional)");
        considerations.add("Consider future investments and life events that may affect deductions");
        
        if (input.getTotalDeductions().compareTo(new BigDecimal("50000")) < 0) {
            considerations.add("⚠️ You have minimal deductions. Consider investing in tax-saving instruments for better planning");
        }
        
        if (input.getDeduction80C() == null || input.getDeduction80C().compareTo(new BigDecimal("150000")) < 0) {
            considerations.add("💡 You can increase 80C deductions up to ₹1.5 lakh for additional savings");
        }

        return considerations;
    }

    /**
     * Calculate break-even deductions amount
     */
    private BigDecimal calculateBreakEvenDeductions(TaxCalculationResult oldResult, 
                                                    TaxCalculationResult newResult) {
        // Simplified break-even calculation
        // This is the deductions amount at which both regimes would have equal tax
        BigDecimal taxDifference = newResult.getFinalTaxLiability()
                .subtract(oldResult.getFinalTaxLiability());
        
        // Assuming average 30% tax rate on deductions
        BigDecimal breakEvenDeductions = taxDifference.divide(new BigDecimal("0.30"), 0, RoundingMode.HALF_UP);
        
        return breakEvenDeductions.max(BigDecimal.ZERO);
    }

    /**
     * Generate break-even analysis
     */
    private String generateBreakEvenAnalysis(BigDecimal breakEvenDeductions, TaxCalculationInput input) {
        BigDecimal currentDeductions = input.getTotalDeductions();
        
        if (currentDeductions.compareTo(breakEvenDeductions) > 0) {
            BigDecimal excess = currentDeductions.subtract(breakEvenDeductions);
            return String.format("Your current deductions (₹%s) exceed the break-even point (₹%s) by ₹%s, " +
                    "making old regime beneficial.",
                    formatAmount(currentDeductions), 
                    formatAmount(breakEvenDeductions),
                    formatAmount(excess));
        } else {
            BigDecimal shortfall = breakEvenDeductions.subtract(currentDeductions);
            return String.format("You would need ₹%s more in deductions (total ₹%s) to make old regime beneficial. " +
                    "Current deductions: ₹%s",
                    formatAmount(shortfall),
                    formatAmount(breakEvenDeductions),
                    formatAmount(currentDeductions));
        }
    }

    /**
     * Format amount for display
     */
    private String formatAmount(BigDecimal amount) {
        return String.format("%,d", amount.setScale(0, RoundingMode.HALF_UP).longValue());
    }
}

