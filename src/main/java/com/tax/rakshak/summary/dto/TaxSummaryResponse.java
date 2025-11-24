package com.tax.rakshak.summary.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Complete tax summary response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaxSummaryResponse {

    // Personal details
    private PersonalDetails personalDetails;
    
    // Income summary
    private IncomeSummary incomeSummary;
    
    // Deductions summary
    private DeductionsSummary deductionsSummary;
    
    // Tax computation
    private TaxComputation taxComputation;
    
    // Refund/Demand
    private RefundDemand refundDemand;
    
    // Savings suggestions
    private List<SavingsSuggestion> savingsSuggestions;
    
    // Regime comparison
    private RegimeComparison regimeComparison;
    
    // Key highlights
    private List<String> keyHighlights;
    
    // Important dates
    private ImportantDates importantDates;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PersonalDetails {
        private String name;
        private String pan;
        private String assessmentYear;
        private String financialYear;
        private String residentialStatus;
        private String age;
        private Boolean isSeniorCitizen;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IncomeSummary {
        private BigDecimal salaryIncome;
        private BigDecimal housePropertyIncome;
        private BigDecimal businessIncome;
        private BigDecimal capitalGains;
        private BigDecimal vdaIncome;
        private BigDecimal otherSources;
        private BigDecimal grossTotalIncome;
        private String topIncomeSource;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeductionsSummary {
        private BigDecimal section80C;
        private BigDecimal section80D;
        private BigDecimal section80CCD1B;
        private BigDecimal otherDeductions;
        private BigDecimal totalDeductions;
        private BigDecimal utilizationPercentage;
        private BigDecimal unutilized80C;
        private BigDecimal unutilized80D;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TaxComputation {
        private BigDecimal taxableIncome;
        private BigDecimal taxBeforeRebate;
        private BigDecimal rebate87A;
        private BigDecimal taxAfterRebate;
        private BigDecimal surcharge;
        private BigDecimal healthEducationCess;
        private BigDecimal totalTaxLiability;
        private String effectiveTaxRate;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefundDemand {
        private BigDecimal advanceTax;
        private BigDecimal tdsOnSalary;
        private BigDecimal tdsOther;
        private BigDecimal tcs;
        private BigDecimal selfAssessmentTax;
        private BigDecimal totalTaxPaid;
        private String status;              // REFUND, DEMAND, NIL
        private BigDecimal amount;
        private String message;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SavingsSuggestion {
        private String category;
        private String suggestion;
        private BigDecimal potentialSaving;
        private String priority;            // HIGH, MEDIUM, LOW
        private String actionRequired;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RegimeComparison {
        private String recommendedRegime;
        private BigDecimal oldRegimeTax;
        private BigDecimal newRegimeTax;
        private BigDecimal savings;
        private String reason;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ImportantDates {
        private String itrFilingDueDate;
        private String belatedFilingDueDate;
        private String assessmentCompletionDate;
        private List<String> upcomingDeadlines;
    }
}

