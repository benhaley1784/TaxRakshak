package com.tax.rakshak.deductions.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Input for Section 80D deductions (Health Insurance)
 * Limits vary by age and family member
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Section80DInput {

    // Self and family (spouse + children)
    private BigDecimal selfAndFamilyPremium;
    private AgeCategory selfAgeCategory;

    // Parents
    private BigDecimal parentsPremium;
    private AgeCategory parentsAgeCategory;

    // Preventive health check-up (within overall limit)
    private BigDecimal preventiveHealthCheckup;

    // Medical expenditure for senior citizen parents (no insurance)
    private BigDecimal medicalExpenditureSeniorParents;

    /**
     * Age category for 80D calculation
     */
    public enum AgeCategory {
        BELOW_60("Below 60 years", 25000),
        SENIOR_60_AND_ABOVE("60 years and above (Senior Citizen)", 50000);

        private final String description;
        private final int limit;

        AgeCategory(String description, int limit) {
            this.description = description;
            this.limit = limit;
        }

        public String getDescription() {
            return description;
        }

        public int getLimit() {
            return limit;
        }
    }

    /**
     * Get total premiums paid
     */
    public BigDecimal getTotalPremiums() {
        BigDecimal total = BigDecimal.ZERO;

        if (selfAndFamilyPremium != null) total = total.add(selfAndFamilyPremium);
        if (parentsPremium != null) total = total.add(parentsPremium);
        if (preventiveHealthCheckup != null) total = total.add(preventiveHealthCheckup);
        if (medicalExpenditureSeniorParents != null) total = total.add(medicalExpenditureSeniorParents);

        return total;
    }
}

