package com.tax.rakshak.regime.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Input for tax calculation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaxCalculationInput {

    @NotNull(message = "Financial year is required")
    private String financialYear;

    @NotNull(message = "Gross salary is required")
    @Min(value = 0, message = "Gross salary must be positive")
    private BigDecimal grossSalary;

    // Exemptions under Section 10
    private BigDecimal hraExemption;
    private BigDecimal lta;
    private BigDecimal otherExemptions;

    // Deductions under Chapter VI-A (applicable only in old regime)
    private BigDecimal deduction80C;          // Max: 1,50,000
    private BigDecimal deduction80CCD1B;      // Max: 50,000 (NPS)
    private BigDecimal deduction80D;          // Max: 25,000/50,000
    private BigDecimal deduction80DD;         // Disabled dependent
    private BigDecimal deduction80DDB;        // Medical treatment
    private BigDecimal deduction80E;          // Education loan interest
    private BigDecimal deduction80G;          // Donations
    private BigDecimal deduction80GG;         // Rent paid (no HRA)
    private BigDecimal deduction80TTA;        // Savings account interest
    private BigDecimal deduction80TTB;        // Senior citizen interest

    // Standard deduction (applicable in both regimes)
    private BigDecimal standardDeduction;

    // Professional tax
    private BigDecimal professionalTax;

    // Other income
    private BigDecimal otherIncome;
    private BigDecimal capitalGainsShortTerm;
    private BigDecimal capitalGainsLongTerm;

    // Age category (for senior citizen benefits)
    private AgeCategory ageCategory;

    public enum AgeCategory {
        BELOW_60("Below 60 years"),
        SENIOR_60_TO_80("60-80 years (Senior Citizen)"),
        SUPER_SENIOR_ABOVE_80("Above 80 years (Super Senior Citizen)");

        private final String description;

        AgeCategory(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Get total deductions (for old regime)
     */
    public BigDecimal getTotalDeductions() {
        return add(
                deduction80C,
                deduction80CCD1B,
                deduction80D,
                deduction80DD,
                deduction80DDB,
                deduction80E,
                deduction80G,
                deduction80GG,
                deduction80TTA,
                deduction80TTB
        );
    }

    /**
     * Get total exemptions
     */
    public BigDecimal getTotalExemptions() {
        return add(hraExemption, lta, otherExemptions);
    }

    private BigDecimal add(BigDecimal... values) {
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal value : values) {
            if (value != null) {
                sum = sum.add(value);
            }
        }
        return sum;
    }
}

