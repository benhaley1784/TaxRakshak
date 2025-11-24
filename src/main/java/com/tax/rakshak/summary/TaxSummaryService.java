package com.tax.rakshak.summary;

import com.tax.rakshak.summary.dto.TaxSummaryResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Service to generate comprehensive tax summary
 */
@Slf4j
@Service
public class TaxSummaryService {

    /**
     * Generate complete tax summary
     */
    public TaxSummaryResponse generateTaxSummary(TaxSummaryInput input) {
        log.info("Generating tax summary for PAN: {}", maskPAN(input.getPan()));

        TaxSummaryResponse.PersonalDetails personalDetails = buildPersonalDetails(input);
        TaxSummaryResponse.IncomeSummary incomeSummary = buildIncomeSummary(input);
        TaxSummaryResponse.DeductionsSummary deductionsSummary = buildDeductionsSummary(input);
        TaxSummaryResponse.TaxComputation taxComputation = buildTaxComputation(input);
        TaxSummaryResponse.RefundDemand refundDemand = buildRefundDemand(input, taxComputation);
        List<TaxSummaryResponse.SavingsSuggestion> savingsSuggestions = generateSavingsSuggestions(input, deductionsSummary);
        TaxSummaryResponse.RegimeComparison regimeComparison = buildRegimeComparison(input);
        List<String> keyHighlights = generateKeyHighlights(input, refundDemand, savingsSuggestions);
        TaxSummaryResponse.ImportantDates importantDates = buildImportantDates(input.getAssessmentYear());

        return TaxSummaryResponse.builder()
                .personalDetails(personalDetails)
                .incomeSummary(incomeSummary)
                .deductionsSummary(deductionsSummary)
                .taxComputation(taxComputation)
                .refundDemand(refundDemand)
                .savingsSuggestions(savingsSuggestions)
                .regimeComparison(regimeComparison)
                .keyHighlights(keyHighlights)
                .importantDates(importantDates)
                .build();
    }

    private TaxSummaryResponse.PersonalDetails buildPersonalDetails(TaxSummaryInput input) {
        return TaxSummaryResponse.PersonalDetails.builder()
                .name(input.getName())
                .pan(input.getPan())
                .assessmentYear(input.getAssessmentYear())
                .financialYear(getFinancialYear(input.getAssessmentYear()))
                .residentialStatus(input.getResidentialStatus())
                .age(input.getAge() != null ? input.getAge() + " years" : "N/A")
                .isSeniorCitizen(input.getAge() != null && input.getAge() >= 60)
                .build();
    }

    private TaxSummaryResponse.IncomeSummary buildIncomeSummary(TaxSummaryInput input) {
        BigDecimal salary = safeValue(input.getSalaryIncome());
        BigDecimal hp = safeValue(input.getHousePropertyIncome());
        BigDecimal business = safeValue(input.getBusinessIncome());
        BigDecimal cg = safeValue(input.getCapitalGains());
        BigDecimal vda = safeValue(input.getVdaIncome());
        BigDecimal other = safeValue(input.getOtherSources());
        
        BigDecimal grossTotal = salary.add(hp).add(business).add(cg).add(vda).add(other);
        
        String topSource = determineTopIncomeSource(salary, hp, business, cg, vda, other);

        return TaxSummaryResponse.IncomeSummary.builder()
                .salaryIncome(salary)
                .housePropertyIncome(hp)
                .businessIncome(business)
                .capitalGains(cg)
                .vdaIncome(vda)
                .otherSources(other)
                .grossTotalIncome(grossTotal)
                .topIncomeSource(topSource)
                .build();
    }

    private TaxSummaryResponse.DeductionsSummary buildDeductionsSummary(TaxSummaryInput input) {
        BigDecimal s80C = safeValue(input.getSection80C());
        BigDecimal s80D = safeValue(input.getSection80D());
        BigDecimal s80CCD1B = safeValue(input.getSection80CCD1B());
        BigDecimal other = safeValue(input.getOtherDeductions());
        
        BigDecimal total = s80C.add(s80D).add(s80CCD1B).add(other);
        
        // Calculate utilization
        BigDecimal max80C = new BigDecimal("150000");
        BigDecimal max80D = input.getAge() != null && input.getAge() >= 60 ? 
                new BigDecimal("100000") : new BigDecimal("50000");
        BigDecimal max80CCD1B = new BigDecimal("50000");
        
        BigDecimal totalPossible = max80C.add(max80D).add(max80CCD1B);
        BigDecimal utilization = totalPossible.compareTo(BigDecimal.ZERO) > 0 ?
                total.multiply(new BigDecimal("100")).divide(totalPossible, 2, RoundingMode.HALF_UP) :
                BigDecimal.ZERO;
        
        BigDecimal unutilized80C = max80C.subtract(s80C).max(BigDecimal.ZERO);
        BigDecimal unutilized80D = max80D.subtract(s80D).max(BigDecimal.ZERO);

        return TaxSummaryResponse.DeductionsSummary.builder()
                .section80C(s80C)
                .section80D(s80D)
                .section80CCD1B(s80CCD1B)
                .otherDeductions(other)
                .totalDeductions(total)
                .utilizationPercentage(utilization)
                .unutilized80C(unutilized80C)
                .unutilized80D(unutilized80D)
                .build();
    }

    private TaxSummaryResponse.TaxComputation buildTaxComputation(TaxSummaryInput input) {
        BigDecimal grossIncome = safeValue(input.getSalaryIncome())
                .add(safeValue(input.getHousePropertyIncome()))
                .add(safeValue(input.getBusinessIncome()))
                .add(safeValue(input.getCapitalGains()))
                .add(safeValue(input.getVdaIncome()))
                .add(safeValue(input.getOtherSources()));
        
        BigDecimal totalDeductions = safeValue(input.getSection80C())
                .add(safeValue(input.getSection80D()))
                .add(safeValue(input.getSection80CCD1B()))
                .add(safeValue(input.getOtherDeductions()));
        
        BigDecimal taxableIncome = grossIncome.subtract(totalDeductions).max(BigDecimal.ZERO);
        
        // Simplified tax calculation (new regime)
        BigDecimal tax = calculateTax(taxableIncome);
        BigDecimal rebate = calculateRebate87A(taxableIncome, tax);
        BigDecimal taxAfterRebate = tax.subtract(rebate).max(BigDecimal.ZERO);
        BigDecimal surcharge = calculateSurcharge(taxableIncome, taxAfterRebate);
        BigDecimal cess = taxAfterRebate.add(surcharge).multiply(new BigDecimal("0.04"))
                .setScale(0, RoundingMode.HALF_UP);
        
        BigDecimal totalTax = taxAfterRebate.add(surcharge).add(cess);
        
        String effectiveRate = grossIncome.compareTo(BigDecimal.ZERO) > 0 ?
                totalTax.multiply(new BigDecimal("100"))
                        .divide(grossIncome, 2, RoundingMode.HALF_UP) + "%" :
                "0%";

        return TaxSummaryResponse.TaxComputation.builder()
                .taxableIncome(taxableIncome)
                .taxBeforeRebate(tax)
                .rebate87A(rebate)
                .taxAfterRebate(taxAfterRebate)
                .surcharge(surcharge)
                .healthEducationCess(cess)
                .totalTaxLiability(totalTax)
                .effectiveTaxRate(effectiveRate)
                .build();
    }

    private TaxSummaryResponse.RefundDemand buildRefundDemand(TaxSummaryInput input, 
                                                               TaxSummaryResponse.TaxComputation taxComp) {
        BigDecimal advanceTax = safeValue(input.getAdvanceTax());
        BigDecimal tdsSalary = safeValue(input.getTdsOnSalary());
        BigDecimal tdsOther = safeValue(input.getTdsOther());
        BigDecimal tcs = safeValue(input.getTcs());
        BigDecimal selfAssessment = safeValue(input.getSelfAssessmentTax());
        
        BigDecimal totalPaid = advanceTax.add(tdsSalary).add(tdsOther).add(tcs).add(selfAssessment);
        
        BigDecimal difference = totalPaid.subtract(taxComp.getTotalTaxLiability());
        
        String status;
        BigDecimal amount;
        String message;
        
        if (difference.compareTo(BigDecimal.ZERO) > 0) {
            status = "REFUND";
            amount = difference;
            message = String.format("🎉 Refund of ₹%,d will be credited to your bank account", 
                    amount.longValue());
        } else if (difference.compareTo(BigDecimal.ZERO) < 0) {
            status = "DEMAND";
            amount = difference.abs();
            message = String.format("⚠️ Additional tax of ₹%,d needs to be paid", 
                    amount.longValue());
        } else {
            status = "NIL";
            amount = BigDecimal.ZERO;
            message = "✅ Your tax liability is fully paid";
        }

        return TaxSummaryResponse.RefundDemand.builder()
                .advanceTax(advanceTax)
                .tdsOnSalary(tdsSalary)
                .tdsOther(tdsOther)
                .tcs(tcs)
                .selfAssessmentTax(selfAssessment)
                .totalTaxPaid(totalPaid)
                .status(status)
                .amount(amount)
                .message(message)
                .build();
    }

    private List<TaxSummaryResponse.SavingsSuggestion> generateSavingsSuggestions(
            TaxSummaryInput input, TaxSummaryResponse.DeductionsSummary deductions) {
        
        List<TaxSummaryResponse.SavingsSuggestion> suggestions = new ArrayList<>();
        
        // 80C unutilized
        if (deductions.getUnutilized80C().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal saving = deductions.getUnutilized80C()
                    .multiply(new BigDecimal("0.30"))
                    .setScale(0, RoundingMode.HALF_UP);
            
            suggestions.add(TaxSummaryResponse.SavingsSuggestion.builder()
                    .category("Section 80C")
                    .suggestion(String.format("Invest ₹%,d more in 80C instruments (PPF, ELSS, LIC, etc.)", 
                            deductions.getUnutilized80C().longValue()))
                    .potentialSaving(saving)
                    .priority("HIGH")
                    .actionRequired("Invest before March 31st")
                    .build());
        }
        
        // 80D unutilized
        if (deductions.getUnutilized80D().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal saving = deductions.getUnutilized80D()
                    .multiply(new BigDecimal("0.30"))
                    .setScale(0, RoundingMode.HALF_UP);
            
            suggestions.add(TaxSummaryResponse.SavingsSuggestion.builder()
                    .category("Section 80D")
                    .suggestion(String.format("Get health insurance for ₹%,d premium", 
                            deductions.getUnutilized80D().longValue()))
                    .potentialSaving(saving)
                    .priority("HIGH")
                    .actionRequired("Purchase health insurance policy")
                    .build());
        }
        
        // NPS 80CCD(1B)
        if (safeValue(input.getSection80CCD1B()).compareTo(new BigDecimal("50000")) < 0) {
            BigDecimal unutilized = new BigDecimal("50000").subtract(safeValue(input.getSection80CCD1B()));
            BigDecimal saving = unutilized.multiply(new BigDecimal("0.30"))
                    .setScale(0, RoundingMode.HALF_UP);
            
            suggestions.add(TaxSummaryResponse.SavingsSuggestion.builder()
                    .category("Section 80CCD(1B)")
                    .suggestion(String.format("Invest ₹%,d in NPS for additional deduction", 
                            unutilized.longValue()))
                    .potentialSaving(saving)
                    .priority("MEDIUM")
                    .actionRequired("Open NPS account and invest")
                    .build());
        }
        
        // Home loan
        if (safeValue(input.getHousePropertyIncome()).compareTo(BigDecimal.ZERO) >= 0) {
            suggestions.add(TaxSummaryResponse.SavingsSuggestion.builder()
                    .category("Home Loan")
                    .suggestion("Consider taking home loan - interest up to ₹2L deductible")
                    .potentialSaving(new BigDecimal("60000"))
                    .priority("LOW")
                    .actionRequired("Plan for property purchase")
                    .build());
        }
        
        return suggestions;
    }

    private TaxSummaryResponse.RegimeComparison buildRegimeComparison(TaxSummaryInput input) {
        BigDecimal taxableIncome = calculateTaxableIncome(input);
        
        // Old regime (with deductions)
        BigDecimal oldRegimeTax = calculateTax(taxableIncome);
        
        // New regime (without deductions)
        BigDecimal grossIncome = safeValue(input.getSalaryIncome())
                .add(safeValue(input.getHousePropertyIncome()))
                .add(safeValue(input.getBusinessIncome()))
                .add(safeValue(input.getCapitalGains()))
                .add(safeValue(input.getVdaIncome()))
                .add(safeValue(input.getOtherSources()));
        BigDecimal newRegimeTax = calculateTax(grossIncome);
        
        BigDecimal savings = oldRegimeTax.subtract(newRegimeTax);
        String recommended = savings.compareTo(BigDecimal.ZERO) > 0 ? "NEW" : "OLD";
        String reason = savings.compareTo(BigDecimal.ZERO) > 0 ?
                String.format("New regime saves ₹%,d", savings.longValue()) :
                String.format("Old regime saves ₹%,d", savings.abs().longValue());

        return TaxSummaryResponse.RegimeComparison.builder()
                .recommendedRegime(recommended)
                .oldRegimeTax(oldRegimeTax)
                .newRegimeTax(newRegimeTax)
                .savings(savings.abs())
                .reason(reason)
                .build();
    }

    private List<String> generateKeyHighlights(TaxSummaryInput input, 
                                               TaxSummaryResponse.RefundDemand refundDemand,
                                               List<TaxSummaryResponse.SavingsSuggestion> suggestions) {
        List<String> highlights = new ArrayList<>();
        
        highlights.add(refundDemand.getMessage());
        
        if (!suggestions.isEmpty()) {
            BigDecimal totalSavings = suggestions.stream()
                    .map(TaxSummaryResponse.SavingsSuggestion::getPotentialSaving)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            highlights.add(String.format("💰 Potential tax savings: ₹%,d with suggested investments", 
                    totalSavings.longValue()));
        }
        
        BigDecimal taxableIncome = calculateTaxableIncome(input);
        if (taxableIncome.compareTo(new BigDecimal("700000")) <= 0) {
            highlights.add("✨ Eligible for rebate u/s 87A (income ≤ ₹7L)");
        }
        
        if (input.getAge() != null && input.getAge() >= 60) {
            highlights.add("👴 Senior citizen benefits: Higher deduction limits available");
        }
        
        return highlights;
    }

    private TaxSummaryResponse.ImportantDates buildImportantDates(String assessmentYear) {
        // Simplified - actual dates depend on AY
        String itrDueDate = "July 31, 2025";
        String belatedDueDate = "December 31, 2025";
        String assessmentDate = "March 31, 2027";
        
        List<String> upcomingDeadlines = Arrays.asList(
                "March 31: End of financial year",
                "July 31: ITR filing deadline (for individuals)",
                "September 30: First quarter advance tax",
                "December 15: Second quarter advance tax"
        );

        return TaxSummaryResponse.ImportantDates.builder()
                .itrFilingDueDate(itrDueDate)
                .belatedFilingDueDate(belatedDueDate)
                .assessmentCompletionDate(assessmentDate)
                .upcomingDeadlines(upcomingDeadlines)
                .build();
    }

    // Helper methods

    private BigDecimal calculateTax(BigDecimal income) {
        BigDecimal tax = BigDecimal.ZERO;
        
        // New regime slabs (AY 2025-26)
        if (income.compareTo(new BigDecimal("300000")) > 0) {
            BigDecimal taxable = income.subtract(new BigDecimal("300000"))
                    .min(new BigDecimal("300000"));
            tax = tax.add(taxable.multiply(new BigDecimal("0.05")));
        }
        if (income.compareTo(new BigDecimal("600000")) > 0) {
            BigDecimal taxable = income.subtract(new BigDecimal("600000"))
                    .min(new BigDecimal("300000"));
            tax = tax.add(taxable.multiply(new BigDecimal("0.10")));
        }
        if (income.compareTo(new BigDecimal("900000")) > 0) {
            BigDecimal taxable = income.subtract(new BigDecimal("900000"))
                    .min(new BigDecimal("300000"));
            tax = tax.add(taxable.multiply(new BigDecimal("0.15")));
        }
        if (income.compareTo(new BigDecimal("1200000")) > 0) {
            BigDecimal taxable = income.subtract(new BigDecimal("1200000"))
                    .min(new BigDecimal("300000"));
            tax = tax.add(taxable.multiply(new BigDecimal("0.20")));
        }
        if (income.compareTo(new BigDecimal("1500000")) > 0) {
            BigDecimal taxable = income.subtract(new BigDecimal("1500000"));
            tax = tax.add(taxable.multiply(new BigDecimal("0.30")));
        }
        
        return tax.setScale(0, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateRebate87A(BigDecimal taxableIncome, BigDecimal tax) {
        if (taxableIncome.compareTo(new BigDecimal("700000")) <= 0) {
            return tax.min(new BigDecimal("25000"));
        }
        return BigDecimal.ZERO;
    }

    private BigDecimal calculateSurcharge(BigDecimal income, BigDecimal tax) {
        // Surcharge for income > 50L (10%), > 1Cr (15%), etc.
        if (income.compareTo(new BigDecimal("5000000")) > 0) {
            return tax.multiply(new BigDecimal("0.10"))
                    .setScale(0, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO;
    }

    private BigDecimal calculateTaxableIncome(TaxSummaryInput input) {
        BigDecimal gross = safeValue(input.getSalaryIncome())
                .add(safeValue(input.getHousePropertyIncome()))
                .add(safeValue(input.getBusinessIncome()))
                .add(safeValue(input.getCapitalGains()))
                .add(safeValue(input.getVdaIncome()))
                .add(safeValue(input.getOtherSources()));
        
        BigDecimal deductions = safeValue(input.getSection80C())
                .add(safeValue(input.getSection80D()))
                .add(safeValue(input.getSection80CCD1B()))
                .add(safeValue(input.getOtherDeductions()));
        
        return gross.subtract(deductions).max(BigDecimal.ZERO);
    }

    private String determineTopIncomeSource(BigDecimal... amounts) {
        String[] sources = {"Salary", "House Property", "Business", "Capital Gains", "VDA", "Other Sources"};
        BigDecimal max = BigDecimal.ZERO;
        int maxIndex = 0;
        
        for (int i = 0; i < amounts.length; i++) {
            if (amounts[i].compareTo(max) > 0) {
                max = amounts[i];
                maxIndex = i;
            }
        }
        
        return sources[maxIndex];
    }

    private String getFinancialYear(String assessmentYear) {
        String[] parts = assessmentYear.split("-");
        int startYear = Integer.parseInt(parts[0]) - 1;
        int endYear = Integer.parseInt(parts[1]) - 1;
        return startYear + "-" + String.format("%02d", endYear);
    }

    private BigDecimal safeValue(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private String maskPAN(String pan) {
        if (pan == null || pan.length() < 10) return "INVALID";
        return pan.substring(0, 3) + "XXX" + pan.substring(6, 10);
    }

    /**
     * Input DTO for tax summary
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class TaxSummaryInput {
        private String name;
        private String pan;
        private String assessmentYear;
        private String residentialStatus;
        private Integer age;
        
        private BigDecimal salaryIncome;
        private BigDecimal housePropertyIncome;
        private BigDecimal businessIncome;
        private BigDecimal capitalGains;
        private BigDecimal vdaIncome;
        private BigDecimal otherSources;
        
        private BigDecimal section80C;
        private BigDecimal section80D;
        private BigDecimal section80CCD1B;
        private BigDecimal otherDeductions;
        
        private BigDecimal advanceTax;
        private BigDecimal tdsOnSalary;
        private BigDecimal tdsOther;
        private BigDecimal tcs;
        private BigDecimal selfAssessmentTax;
    }
}

