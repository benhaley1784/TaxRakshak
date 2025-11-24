package com.tax.rakshak.othersources.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Interest income from various sources
 * Deduction under 80TTA (₹10,000) or 80TTB (₹50,000 for senior citizens)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterestIncomeInput {

    private List<InterestSource> interestSources;
    private Boolean isSeniorCitizen;      // 80TTB if yes, 80TTA if no
    private Boolean isSuperSeniorCitizen; // Age >= 80 years
    
    /**
     * Single interest source
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InterestSource {
        private String sourceName;         // Bank name, company name
        private InterestType interestType;
        private BigDecimal interestAmount;
        private BigDecimal tdsDeducted;    // TDS u/s 194A
        
        public enum InterestType {
            SAVINGS_ACCOUNT("Savings Bank Account"),
            FIXED_DEPOSIT("Fixed Deposit/Term Deposit"),
            RECURRING_DEPOSIT("Recurring Deposit"),
            POST_OFFICE("Post Office Savings/FD/RD"),
            COMPANY_DEPOSIT("Company Deposit"),
            BONDS("Bonds/Debentures"),
            OTHERS("Other Interest Income");

            private final String description;

            InterestType(String description) {
                this.description = description;
            }

            public String getDescription() {
                return description;
            }
        }
    }
}

