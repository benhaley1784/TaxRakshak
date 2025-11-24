package com.tax.rakshak.salary.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Input for Section 10 allowances calculation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Section10AllowancesInput {

    // Section 10(5) - LTA (Leave Travel Allowance)
    private BigDecimal ltaReceived;
    private BigDecimal ltaExpenses;  // Actual travel expenses

    // Section 10(14) - Children Education Allowance
    private BigDecimal childrenEducationAllowance;
    private Integer numberOfChildren;

    // Section 10(14) - Children Hostel Allowance
    private BigDecimal childrenHostelAllowance;

    // Section 10(14) - Uniform Allowance
    private BigDecimal uniformAllowance;

    // Section 10(14) - Transport Allowance
    private BigDecimal transportAllowance;

    // Section 10(14) - Telephone/Mobile Reimbursement
    private BigDecimal telephoneReimbursement;

    // Section 10(14) - Books and Periodicals
    private BigDecimal booksAndPeriodicals;

    // Section 10(14) - Helper Allowance
    private BigDecimal helperAllowance;

    // Section 10(13A) - HRA (separate calculation)
    private HraCalculationInput hraInput;

    // Section 10(10AA) - Gratuity
    private BigDecimal gratuity;

    // Section 10(10) - Leave Encashment
    private BigDecimal leaveEncashment;

    // Section 10(10C) - Voluntary Retirement
    private BigDecimal voluntaryRetirementBenefit;
}

