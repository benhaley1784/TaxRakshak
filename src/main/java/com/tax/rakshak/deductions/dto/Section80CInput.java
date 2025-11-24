package com.tax.rakshak.deductions.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Input for Section 80C deductions
 * Maximum limit: ₹1,50,000
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Section80CInput {

    // Life Insurance Premium
    private BigDecimal lifeInsurancePremium;

    // Public Provident Fund (PPF)
    private BigDecimal ppfContribution;

    // Employee Provident Fund (EPF)
    private BigDecimal epfContribution;

    // Equity Linked Savings Scheme (ELSS)
    private BigDecimal elssMutualFunds;

    // National Savings Certificate (NSC)
    private BigDecimal nscInvestment;

    // Tax Saving Fixed Deposit (5 years)
    private BigDecimal taxSavingFd;

    // Sukanya Samriddhi Yojana
    private BigDecimal sukanyaSamriddhiYojana;

    // Senior Citizens Savings Scheme (SCSS)
    private BigDecimal scss;

    // Home Loan Principal Repayment
    private BigDecimal homeLoanPrincipal;

    // Tuition Fees (max 2 children)
    private BigDecimal tuitionFees;
    private Integer numberOfChildren;

    // Unit Linked Insurance Plan (ULIP)
    private BigDecimal ulip;

    // National Pension System (NPS) - Employee contribution
    private BigDecimal npsEmployeeContribution;

    // Other 80C investments
    private BigDecimal otherInvestments;

    /**
     * Get total 80C investments
     */
    public BigDecimal getTotalInvestments() {
        BigDecimal total = BigDecimal.ZERO;

        if (lifeInsurancePremium != null) total = total.add(lifeInsurancePremium);
        if (ppfContribution != null) total = total.add(ppfContribution);
        if (epfContribution != null) total = total.add(epfContribution);
        if (elssMutualFunds != null) total = total.add(elssMutualFunds);
        if (nscInvestment != null) total = total.add(nscInvestment);
        if (taxSavingFd != null) total = total.add(taxSavingFd);
        if (sukanyaSamriddhiYojana != null) total = total.add(sukanyaSamriddhiYojana);
        if (scss != null) total = total.add(scss);
        if (homeLoanPrincipal != null) total = total.add(homeLoanPrincipal);
        if (tuitionFees != null) total = total.add(tuitionFees);
        if (ulip != null) total = total.add(ulip);
        if (npsEmployeeContribution != null) total = total.add(npsEmployeeContribution);
        if (otherInvestments != null) total = total.add(otherInvestments);

        return total;
    }
}

