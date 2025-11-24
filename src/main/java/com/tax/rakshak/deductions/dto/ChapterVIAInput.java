package com.tax.rakshak.deductions.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Complete input for all Chapter VI-A deductions
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChapterVIAInput {

    @NotNull(message = "Assessment year is required")
    private String assessmentYear;

    // Section 80C (max ₹1,50,000)
    private Section80CInput section80C;

    // Section 80CCC - Pension fund contribution (within 80C limit)
    private BigDecimal section80CCC;

    // Section 80CCD(1) - NPS employee contribution (within 80C limit)
    // Already included in Section80CInput

    // Section 80CCD(1B) - Additional NPS (max ₹50,000, over and above 80C)
    private BigDecimal section80CCD1B;

    // Section 80CCD(2) - Employer NPS contribution (max 10% of basic+DA, not part of 1.5L limit)
    private BigDecimal section80CCD2;
    private BigDecimal basicSalary;  // For 80CCD(2) calculation

    // Section 80D - Health insurance
    private Section80DInput section80D;

    // Section 80DD - Disabled dependent (₹75,000 or ₹1,25,000)
    private BigDecimal section80DD;
    private DisabilityLevel disabilityLevel;

    // Section 80DDB - Medical treatment for specified diseases
    private BigDecimal section80DDB;
    private Section80DInput.AgeCategory patientAge;

    // Section 80E - Education loan interest (no limit)
    private BigDecimal section80E;

    // Section 80EE - First-time home buyer interest (additional ₹50,000, now discontinued)
    private BigDecimal section80EE;

    // Section 80EEA - Affordable housing loan interest (₹1,50,000)
    private BigDecimal section80EEA;

    // Section 80EEB - Electric vehicle loan interest (₹1,50,000)
    private BigDecimal section80EEB;

    // Section 80G - Donations
    private BigDecimal section80G100Percent;  // 100% deduction
    private BigDecimal section80G50Percent;   // 50% deduction

    // Section 80GG - Rent paid (when no HRA received)
    private BigDecimal section80GG;
    private BigDecimal totalIncome;
    private BigDecimal rentPaid;

    // Section 80GGA - Scientific research donations (100%)
    private BigDecimal section80GGA;

    // Section 80GGC - Political party donations
    private BigDecimal section80GGC;

    // Section 80TTA - Savings account interest (max ₹10,000, below 60 years)
    private BigDecimal section80TTA;
    private Integer taxpayerAge;

    // Section 80TTB - Interest on deposits (max ₹50,000, senior citizens)
    private BigDecimal section80TTB;

    // Section 80U - Self disability (₹75,000 or ₹1,25,000)
    private BigDecimal section80U;
    private DisabilityLevel selfDisabilityLevel;

    /**
     * Disability level for 80DD and 80U
     */
    public enum DisabilityLevel {
        NORMAL("40% to 79% disability", 75000),
        SEVERE("80% and above disability", 125000);

        private final String description;
        private final int deduction;

        DisabilityLevel(String description, int deduction) {
            this.description = description;
            this.deduction = deduction;
        }

        public String getDescription() {
            return description;
        }

        public int getDeduction() {
            return deduction;
        }
    }
}

