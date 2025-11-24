package com.tax.rakshak.othersources.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Freelance/Professional income
 * Can opt for presumptive taxation (Section 44ADA) @ 50% of receipts
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FreelanceIncomeInput {

    private BigDecimal totalReceipts;
    private BigDecimal cashReceipts;           // Receipts in cash (affects presumptive rate)
    
    // Actual expense method
    private Boolean useActualExpenses;
    private BigDecimal actualExpenses;         // Total expenses incurred
    private BigDecimal depreciation;
    
    // Presumptive taxation (Section 44ADA)
    private Boolean usePresumptiveTaxation;    // Default true if receipts < ₹50L
    private BigDecimal presumptiveIncomeRate;  // 50% for non-cash, 50% for all if < ₹50L
    
    // Professional details
    private ProfessionType professionType;
    private BigDecimal tdsDeducted;            // TDS u/s 194J
    
    public enum ProfessionType {
        SOFTWARE_DEVELOPER("Software Development/IT Consulting"),
        CONSULTANT("Business/Management Consultant"),
        DESIGNER("Graphic/Web Designer"),
        WRITER("Content Writer/Copywriter"),
        CA_LAWYER("CA/Lawyer/Doctor"),
        PHOTOGRAPHER("Photographer/Videographer"),
        TRAINER("Trainer/Coach"),
        OTHER("Other Professional Services");

        private final String description;

        ProfessionType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}

