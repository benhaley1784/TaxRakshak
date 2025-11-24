package com.tax.rakshak.salary.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Complete salary income calculation result
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalaryIncomeResult {

    private String financialYear;

    // Gross salary breakdown
    private BigDecimal basicSalary;
    private BigDecimal dearnessAllowance;
    private BigDecimal specialAllowance;
    private BigDecimal bonuses;
    private BigDecimal commissions;
    private BigDecimal otherAllowances;
    private BigDecimal grossSalary;

    // Section 10 exemptions
    private Section10AllowancesResult section10Exemptions;
    private BigDecimal totalExemptions;

    // Standard deduction
    private BigDecimal standardDeduction;
    private String standardDeductionExplanation;

    // Professional tax
    private BigDecimal professionalTax;

    // Net taxable salary
    private BigDecimal netTaxableSalary;

    // Summary
    private String summary;

    /**
     * Get effective tax rate on gross
     */
    public BigDecimal getSavingsPercentage() {
        if (grossSalary.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal savings = grossSalary.subtract(netTaxableSalary);
        return savings.multiply(new BigDecimal("100"))
                .divide(grossSalary, 2, java.math.RoundingMode.HALF_UP);
    }
}

