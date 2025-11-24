package com.tax.rakshak.regime;

import com.tax.rakshak.regime.dto.TaxCalculationInput;
import com.tax.rakshak.regime.dto.TaxCalculationResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Tax calculator for both regimes
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TaxCalculator {

    private final TaxSlabConfig slabConfig;

    /**
     * Calculate tax for a given regime
     */
    public TaxCalculationResult calculate(TaxCalculationInput input, TaxRegime regime) {
        log.debug("Calculating tax for regime: {}", regime);

        // Step 1: Calculate net salary
        BigDecimal grossSalary = input.getGrossSalary();
        BigDecimal totalExemptions = input.getTotalExemptions();
        BigDecimal standardDeduction = slabConfig.getStandardDeduction(regime, input.getFinancialYear());
        BigDecimal professionalTax = input.getProfessionalTax() != null ? 
                input.getProfessionalTax() : BigDecimal.ZERO;

        BigDecimal netSalary = grossSalary
                .subtract(totalExemptions)
                .subtract(standardDeduction)
                .subtract(professionalTax);

        // Step 2: Apply deductions (only for old regime)
        BigDecimal totalDeductions = BigDecimal.ZERO;
        List<TaxCalculationResult.DeductionBreakdown> deductionBreakdown = new ArrayList<>();
        
        if (regime == TaxRegime.OLD_REGIME) {
            totalDeductions = input.getTotalDeductions();
            deductionBreakdown = generateDeductionBreakdown(input);
        }

        // Step 3: Calculate taxable income
        BigDecimal taxableIncome = netSalary.subtract(totalDeductions).max(BigDecimal.ZERO);

        // Step 4: Calculate tax based on slabs
        List<TaxSlabConfig.TaxSlab> slabs = regime == TaxRegime.OLD_REGIME ?
                slabConfig.getOldRegimeSlabs(input.getFinancialYear()) :
                slabConfig.getNewRegimeSlabs(input.getFinancialYear());

        List<TaxCalculationResult.TaxSlabBreakdown> slabBreakdown = new ArrayList<>();
        BigDecimal baseTax = BigDecimal.ZERO;

        for (TaxSlabConfig.TaxSlab slab : slabs) {
            BigDecimal incomeInSlab = slab.getTaxableAmountInSlab(taxableIncome);
            if (incomeInSlab.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal taxInSlab = incomeInSlab
                        .multiply(slab.getRate())
                        .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
                
                baseTax = baseTax.add(taxInSlab);

                String slabDescription;
                if (slab.getTo() == null) {
                    slabDescription = String.format("Above ₹%s", formatAmount(slab.getFrom()));
                } else {
                    slabDescription = String.format("₹%s - ₹%s", 
                            formatAmount(slab.getFrom()), formatAmount(slab.getTo()));
                }

                slabBreakdown.add(TaxCalculationResult.TaxSlabBreakdown.builder()
                        .slab(slabDescription)
                        .incomeInSlab(incomeInSlab)
                        .taxRate(slab.getRate())
                        .taxAmount(taxInSlab)
                        .build());
            }
        }

        // Step 5: Add surcharge
        BigDecimal surchargeRate = slabConfig.getSurchargeRate(taxableIncome);
        BigDecimal surcharge = baseTax
                .multiply(surchargeRate)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        // Step 6: Add health and education cess
        BigDecimal cessRate = slabConfig.getCessRate();
        BigDecimal healthEducationCess = baseTax.add(surcharge)
                .multiply(cessRate)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        // Step 7: Calculate total tax liability
        BigDecimal totalTaxLiability = baseTax.add(surcharge).add(healthEducationCess);

        // Step 8: Apply rebate under Section 87A
        BigDecimal rebateU87A = BigDecimal.ZERO;
        BigDecimal rebateLimit = slabConfig.getRebateIncomeLimit(regime, input.getFinancialYear());
        
        if (taxableIncome.compareTo(rebateLimit) <= 0) {
            BigDecimal maxRebate = slabConfig.getRebateU87A(regime, input.getFinancialYear());
            rebateU87A = totalTaxLiability.min(maxRebate);
        }

        BigDecimal finalTaxLiability = totalTaxLiability.subtract(rebateU87A).max(BigDecimal.ZERO);

        // Round to nearest rupee
        finalTaxLiability = finalTaxLiability.setScale(0, RoundingMode.HALF_UP);

        // Step 9: Calculate monthly and effective rate
        BigDecimal monthlyTaxLiability = finalTaxLiability
                .divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP);
        
        BigDecimal effectiveTaxRate = BigDecimal.ZERO;
        if (grossSalary.compareTo(BigDecimal.ZERO) > 0) {
            effectiveTaxRate = finalTaxLiability
                    .divide(grossSalary, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
        }

        return TaxCalculationResult.builder()
                .regime(regime)
                .financialYear(input.getFinancialYear())
                .grossSalary(grossSalary)
                .totalExemptions(totalExemptions)
                .standardDeduction(standardDeduction)
                .professionalTax(professionalTax)
                .netSalary(netSalary)
                .totalDeductions(totalDeductions)
                .deductionBreakdown(deductionBreakdown)
                .taxableIncome(taxableIncome)
                .taxSlabBreakdown(slabBreakdown)
                .baseTax(baseTax)
                .surcharge(surcharge)
                .healthEducationCess(healthEducationCess)
                .totalTaxLiability(totalTaxLiability)
                .rebateU87A(rebateU87A)
                .finalTaxLiability(finalTaxLiability)
                .monthlyTaxLiability(monthlyTaxLiability)
                .effectiveTaxRate(effectiveTaxRate)
                .build();
    }

    /**
     * Generate deduction breakdown
     */
    private List<TaxCalculationResult.DeductionBreakdown> generateDeductionBreakdown(TaxCalculationInput input) {
        List<TaxCalculationResult.DeductionBreakdown> breakdown = new ArrayList<>();

        if (input.getDeduction80C() != null && input.getDeduction80C().compareTo(BigDecimal.ZERO) > 0) {
            breakdown.add(TaxCalculationResult.DeductionBreakdown.builder()
                    .section("80C")
                    .description("PPF, ELSS, Insurance, etc.")
                    .amount(input.getDeduction80C())
                    .limit(new BigDecimal("150000"))
                    .build());
        }

        if (input.getDeduction80CCD1B() != null && input.getDeduction80CCD1B().compareTo(BigDecimal.ZERO) > 0) {
            breakdown.add(TaxCalculationResult.DeductionBreakdown.builder()
                    .section("80CCD(1B)")
                    .description("Additional NPS contribution")
                    .amount(input.getDeduction80CCD1B())
                    .limit(new BigDecimal("50000"))
                    .build());
        }

        if (input.getDeduction80D() != null && input.getDeduction80D().compareTo(BigDecimal.ZERO) > 0) {
            breakdown.add(TaxCalculationResult.DeductionBreakdown.builder()
                    .section("80D")
                    .description("Health insurance premium")
                    .amount(input.getDeduction80D())
                    .limit(new BigDecimal("25000"))
                    .build());
        }

        if (input.getDeduction80E() != null && input.getDeduction80E().compareTo(BigDecimal.ZERO) > 0) {
            breakdown.add(TaxCalculationResult.DeductionBreakdown.builder()
                    .section("80E")
                    .description("Education loan interest")
                    .amount(input.getDeduction80E())
                    .limit(null)
                    .build());
        }

        if (input.getDeduction80G() != null && input.getDeduction80G().compareTo(BigDecimal.ZERO) > 0) {
            breakdown.add(TaxCalculationResult.DeductionBreakdown.builder()
                    .section("80G")
                    .description("Donations")
                    .amount(input.getDeduction80G())
                    .limit(null)
                    .build());
        }

        return breakdown;
    }

    private String formatAmount(BigDecimal amount) {
        return String.format("%,d", amount.setScale(0, RoundingMode.HALF_UP).longValue());
    }
}

