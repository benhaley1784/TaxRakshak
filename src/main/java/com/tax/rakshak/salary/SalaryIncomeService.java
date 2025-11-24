package com.tax.rakshak.salary;

import com.tax.rakshak.salary.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Complete salary income calculation service
 * Handles:
 * - Gross salary calculation
 * - HRA exemption (metro/non-metro, 10% rule)
 * - Section 10 allowances
 * - Standard deduction (₹75,000 for FY 2025-26)
 * - Professional tax
 * - Net taxable salary
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SalaryIncomeService {

    private final HraCalculationService hraCalculationService;
    private final Section10AllowancesService section10AllowancesService;

    /**
     * Calculate complete salary income
     */
    public SalaryIncomeResult calculateSalaryIncome(SalaryIncomeInput input) {
        log.info("Calculating salary income for FY: {}", input.getFinancialYear());

        // Step 1: Calculate gross salary
        BigDecimal grossSalary = input.getGrossSalary();
        log.info("Gross Salary: ₹{}", grossSalary);

        // Step 2: Calculate Section 10 exemptions
        Section10AllowancesResult section10Result = null;
        BigDecimal totalExemptions = BigDecimal.ZERO;

        if (input.getSection10Allowances() != null) {
            section10Result = section10AllowancesService.calculateAllowances(input.getSection10Allowances());
            totalExemptions = section10Result.getTotalExempt();
            
            // Add HRA if provided
            if (input.getSection10Allowances().getHraInput() != null) {
                HraCalculationResult hraResult = hraCalculationService.calculateHraExemption(
                        input.getSection10Allowances().getHraInput()
                );
                totalExemptions = totalExemptions.add(hraResult.getExemptHra());
                log.info("HRA Exemption: ₹{}", hraResult.getExemptHra());
            }
        }

        log.info("Total Section 10 Exemptions: ₹{}", totalExemptions);

        // Step 3: Calculate standard deduction
        BigDecimal standardDeduction = getStandardDeduction(input.getFinancialYear(), 
                input.getEmploymentType());
        String standardDeductionExplanation = getStandardDeductionExplanation(
                input.getFinancialYear(), input.getEmploymentType());
        
        log.info("Standard Deduction: ₹{}", standardDeduction);

        // Step 4: Deduct professional tax
        BigDecimal professionalTax = input.getProfessionalTax() != null ? 
                input.getProfessionalTax() : BigDecimal.ZERO;

        // Step 5: Calculate net taxable salary
        BigDecimal netTaxableSalary = grossSalary
                .subtract(totalExemptions)
                .subtract(standardDeduction)
                .subtract(professionalTax)
                .max(BigDecimal.ZERO);

        log.info("Net Taxable Salary: ₹{}", netTaxableSalary);

        // Generate summary
        String summary = generateSummary(grossSalary, totalExemptions, standardDeduction, 
                professionalTax, netTaxableSalary);

        return SalaryIncomeResult.builder()
                .financialYear(input.getFinancialYear())
                .basicSalary(input.getBasicSalary())
                .dearnessAllowance(input.getDearnessAllowance())
                .specialAllowance(input.getSpecialAllowance())
                .bonuses(input.getBonuses())
                .commissions(input.getCommissions())
                .otherAllowances(input.getOtherAllowances())
                .grossSalary(grossSalary)
                .section10Exemptions(section10Result)
                .totalExemptions(totalExemptions)
                .standardDeduction(standardDeduction)
                .standardDeductionExplanation(standardDeductionExplanation)
                .professionalTax(professionalTax)
                .netTaxableSalary(netTaxableSalary)
                .summary(summary)
                .build();
    }

    /**
     * Get standard deduction for financial year
     */
    private BigDecimal getStandardDeduction(String financialYear, SalaryIncomeInput.EmploymentType employmentType) {
        // FY 2025-26: ₹75,000 (announced in Budget 2025)
        if (financialYear.equals("2025-26") || financialYear.equals("2024-25") || 
            financialYear.equals("2023-24")) {
            return new BigDecimal("75000");
        }
        
        // FY 2019-20 to 2022-23: ₹50,000
        return new BigDecimal("50000");
    }

    /**
     * Get standard deduction explanation
     */
    private String getStandardDeductionExplanation(String financialYear, 
                                                    SalaryIncomeInput.EmploymentType employmentType) {
        if (financialYear.equals("2025-26")) {
            return "Standard deduction of ₹75,000 is applicable for salaried individuals " +
                   "and pensioners as per Finance Act 2025 (effective FY 2025-26).";
        } else if (financialYear.equals("2024-25") || financialYear.equals("2023-24")) {
            return "Standard deduction of ₹50,000 (increased to ₹75,000 in Budget 2025) " +
                   "is applicable for salaried individuals and pensioners.";
        }
        
        return "Standard deduction of ₹50,000 is applicable for salaried individuals and pensioners.";
    }

    /**
     * Generate summary
     */
    private String generateSummary(BigDecimal gross, BigDecimal exemptions, 
                                   BigDecimal standardDeduction, BigDecimal professionalTax,
                                   BigDecimal netTaxable) {
        BigDecimal totalDeductions = exemptions.add(standardDeduction).add(professionalTax);
        BigDecimal savingsPercentage = BigDecimal.ZERO;
        
        if (gross.compareTo(BigDecimal.ZERO) > 0) {
            savingsPercentage = totalDeductions.multiply(new BigDecimal("100"))
                    .divide(gross, 2, RoundingMode.HALF_UP);
        }

        return String.format(
                "Salary Income Summary:\n" +
                "• Gross Salary: ₹%s\n" +
                "• Section 10 Exemptions: ₹%s\n" +
                "• Standard Deduction: ₹%s\n" +
                "• Professional Tax: ₹%s\n" +
                "• Total Deductions: ₹%s (%.2f%% of gross)\n" +
                "• Net Taxable Salary: ₹%s\n\n" +
                "✅ You've reduced your taxable income by ₹%s through allowances and deductions!",
                formatAmount(gross),
                formatAmount(exemptions),
                formatAmount(standardDeduction),
                formatAmount(professionalTax),
                formatAmount(totalDeductions),
                savingsPercentage,
                formatAmount(netTaxable),
                formatAmount(totalDeductions)
        );
    }

    private String formatAmount(BigDecimal amount) {
        return String.format("%,d", amount.setScale(0, RoundingMode.HALF_UP).longValue());
    }
}

