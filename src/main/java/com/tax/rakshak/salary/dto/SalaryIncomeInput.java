package com.tax.rakshak.salary.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Complete salary income input
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalaryIncomeInput {

    @NotNull(message = "Financial year is required")
    private String financialYear;

    // Salary components
    @NotNull(message = "Basic salary is required")
    @Min(value = 0, message = "Basic salary must be positive")
    private BigDecimal basicSalary;

    private BigDecimal dearnessAllowance;
    private BigDecimal specialAllowance;
    private BigDecimal bonuses;
    private BigDecimal commissions;
    private BigDecimal otherAllowances;

    // Section 10 allowances
    private Section10AllowancesInput section10Allowances;

    // Professional tax
    private BigDecimal professionalTax;

    // Employment type (for standard deduction eligibility)
    private EmploymentType employmentType;

    public enum EmploymentType {
        SALARIED("Salaried Employee"),
        PENSIONER("Pensioner");

        private final String description;

        EmploymentType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Get gross salary
     */
    public BigDecimal getGrossSalary() {
        BigDecimal gross = basicSalary;

        if (dearnessAllowance != null) gross = gross.add(dearnessAllowance);
        if (specialAllowance != null) gross = gross.add(specialAllowance);
        if (bonuses != null) gross = gross.add(bonuses);
        if (commissions != null) gross = gross.add(commissions);
        if (otherAllowances != null) gross = gross.add(otherAllowances);

        return gross;
    }
}

