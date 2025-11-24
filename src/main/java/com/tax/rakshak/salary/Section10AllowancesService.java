package com.tax.rakshak.salary;

import com.tax.rakshak.salary.dto.Section10AllowancesInput;
import com.tax.rakshak.salary.dto.Section10AllowancesResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for calculating exemptions under Section 10
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class Section10AllowancesService {

    private final HraCalculationService hraCalculationService;

    /**
     * Calculate all Section 10 allowances
     */
    public Section10AllowancesResult calculateAllowances(Section10AllowancesInput input) {
        log.info("Calculating Section 10 allowances");

        List<Section10AllowancesResult.AllowanceBreakdown> breakdowns = new ArrayList<>();
        BigDecimal totalReceived = BigDecimal.ZERO;
        BigDecimal totalExempt = BigDecimal.ZERO;

        // 1. LTA - Leave Travel Allowance (Section 10(5))
        if (input.getLtaReceived() != null && input.getLtaReceived().compareTo(BigDecimal.ZERO) > 0) {
            var ltaResult = calculateLTA(input);
            breakdowns.add(ltaResult);
            totalReceived = totalReceived.add(ltaResult.getReceived());
            totalExempt = totalExempt.add(ltaResult.getExempt());
        }

        // 2. Children Education Allowance (Section 10(14))
        if (input.getChildrenEducationAllowance() != null && 
            input.getChildrenEducationAllowance().compareTo(BigDecimal.ZERO) > 0) {
            var eduResult = calculateChildrenEducation(input);
            breakdowns.add(eduResult);
            totalReceived = totalReceived.add(eduResult.getReceived());
            totalExempt = totalExempt.add(eduResult.getExempt());
        }

        // 3. Children Hostel Allowance (Section 10(14))
        if (input.getChildrenHostelAllowance() != null && 
            input.getChildrenHostelAllowance().compareTo(BigDecimal.ZERO) > 0) {
            var hostelResult = calculateChildrenHostel(input);
            breakdowns.add(hostelResult);
            totalReceived = totalReceived.add(hostelResult.getReceived());
            totalExempt = totalExempt.add(hostelResult.getExempt());
        }

        // 4. Transport Allowance (Section 10(14))
        if (input.getTransportAllowance() != null && 
            input.getTransportAllowance().compareTo(BigDecimal.ZERO) > 0) {
            var transportResult = calculateTransport(input);
            breakdowns.add(transportResult);
            totalReceived = totalReceived.add(transportResult.getReceived());
            totalExempt = totalExempt.add(transportResult.getExempt());
        }

        // 5. Telephone/Mobile Reimbursement (Section 10(14))
        if (input.getTelephoneReimbursement() != null && 
            input.getTelephoneReimbursement().compareTo(BigDecimal.ZERO) > 0) {
            var phoneResult = calculateTelephoneReimbursement(input);
            breakdowns.add(phoneResult);
            totalReceived = totalReceived.add(phoneResult.getReceived());
            totalExempt = totalExempt.add(phoneResult.getExempt());
        }

        // 6. Uniform Allowance (Section 10(14))
        if (input.getUniformAllowance() != null && 
            input.getUniformAllowance().compareTo(BigDecimal.ZERO) > 0) {
            var uniformResult = calculateUniform(input);
            breakdowns.add(uniformResult);
            totalReceived = totalReceived.add(uniformResult.getReceived());
            totalExempt = totalExempt.add(uniformResult.getExempt());
        }

        // 7. Books and Periodicals (Section 10(14))
        if (input.getBooksAndPeriodicals() != null && 
            input.getBooksAndPeriodicals().compareTo(BigDecimal.ZERO) > 0) {
            var booksResult = calculateBooks(input);
            breakdowns.add(booksResult);
            totalReceived = totalReceived.add(booksResult.getReceived());
            totalExempt = totalExempt.add(booksResult.getExempt());
        }

        // 8. Helper Allowance (Section 10(14))
        if (input.getHelperAllowance() != null && 
            input.getHelperAllowance().compareTo(BigDecimal.ZERO) > 0) {
            var helperResult = calculateHelper(input);
            breakdowns.add(helperResult);
            totalReceived = totalReceived.add(helperResult.getReceived());
            totalExempt = totalExempt.add(helperResult.getExempt());
        }

        BigDecimal totalTaxable = totalReceived.subtract(totalExempt);

        return Section10AllowancesResult.builder()
                .totalReceived(totalReceived)
                .totalExempt(totalExempt)
                .totalTaxable(totalTaxable)
                .allowanceBreakdowns(breakdowns)
                .build();
    }

    /**
     * Calculate LTA exemption (Section 10(5))
     */
    private Section10AllowancesResult.AllowanceBreakdown calculateLTA(Section10AllowancesInput input) {
        BigDecimal received = input.getLtaReceived();
        BigDecimal expenses = input.getLtaExpenses() != null ? input.getLtaExpenses() : BigDecimal.ZERO;
        
        // Exempt = Minimum of (LTA received, Actual expenses)
        BigDecimal exempt = received.min(expenses);
        BigDecimal taxable = received.subtract(exempt);

        String explanation = String.format(
                "LTA is exempt to the extent of actual travel expenses. " +
                "Received: ₹%s, Expenses: ₹%s, Exempt: ₹%s",
                formatAmount(received), formatAmount(expenses), formatAmount(exempt)
        );

        return Section10AllowancesResult.AllowanceBreakdown.builder()
                .allowanceName("Leave Travel Allowance (LTA)")
                .section("10(5)")
                .received(received)
                .exempt(exempt)
                .taxable(taxable)
                .exemptionLimit(expenses)
                .explanation(explanation)
                .build();
    }

    /**
     * Calculate Children Education Allowance (Section 10(14))
     */
    private Section10AllowancesResult.AllowanceBreakdown calculateChildrenEducation(Section10AllowancesInput input) {
        BigDecimal received = input.getChildrenEducationAllowance();
        int children = input.getNumberOfChildren() != null ? input.getNumberOfChildren() : 2;
        
        // Limit: ₹100 per month per child (max 2 children)
        // Annual limit: ₹100 × 12 × 2 = ₹2,400
        BigDecimal limitPerChild = new BigDecimal("1200"); // ₹100 × 12 months
        BigDecimal maxChildren = new BigDecimal(Math.min(children, 2));
        BigDecimal exemptionLimit = limitPerChild.multiply(maxChildren);
        
        BigDecimal exempt = received.min(exemptionLimit);
        BigDecimal taxable = received.subtract(exempt);

        String explanation = String.format(
                "Children Education Allowance is exempt up to ₹100 per month per child (max 2 children). " +
                "Limit: ₹%s, Received: ₹%s, Exempt: ₹%s",
                formatAmount(exemptionLimit), formatAmount(received), formatAmount(exempt)
        );

        return Section10AllowancesResult.AllowanceBreakdown.builder()
                .allowanceName("Children Education Allowance")
                .section("10(14)")
                .received(received)
                .exempt(exempt)
                .taxable(taxable)
                .exemptionLimit(exemptionLimit)
                .explanation(explanation)
                .build();
    }

    /**
     * Calculate Children Hostel Allowance (Section 10(14))
     */
    private Section10AllowancesResult.AllowanceBreakdown calculateChildrenHostel(Section10AllowancesInput input) {
        BigDecimal received = input.getChildrenHostelAllowance();
        int children = input.getNumberOfChildren() != null ? input.getNumberOfChildren() : 2;
        
        // Limit: ₹300 per month per child (max 2 children)
        // Annual limit: ₹300 × 12 × 2 = ₹7,200
        BigDecimal limitPerChild = new BigDecimal("3600"); // ₹300 × 12 months
        BigDecimal maxChildren = new BigDecimal(Math.min(children, 2));
        BigDecimal exemptionLimit = limitPerChild.multiply(maxChildren);
        
        BigDecimal exempt = received.min(exemptionLimit);
        BigDecimal taxable = received.subtract(exempt);

        String explanation = String.format(
                "Children Hostel Allowance is exempt up to ₹300 per month per child (max 2 children). " +
                "Limit: ₹%s, Received: ₹%s, Exempt: ₹%s",
                formatAmount(exemptionLimit), formatAmount(received), formatAmount(exempt)
        );

        return Section10AllowancesResult.AllowanceBreakdown.builder()
                .allowanceName("Children Hostel Allowance")
                .section("10(14)")
                .received(received)
                .exempt(exempt)
                .taxable(taxable)
                .exemptionLimit(exemptionLimit)
                .explanation(explanation)
                .build();
    }

    /**
     * Calculate Transport Allowance (Section 10(14))
     */
    private Section10AllowancesResult.AllowanceBreakdown calculateTransport(Section10AllowancesInput input) {
        BigDecimal received = input.getTransportAllowance();
        
        // Transport allowance is fully taxable from FY 2018-19 onwards
        // (Earlier it was ₹1,600 per month for differently-abled)
        BigDecimal exempt = BigDecimal.ZERO;
        BigDecimal taxable = received;

        String explanation = "Transport allowance is fully taxable from FY 2018-19 onwards.";

        return Section10AllowancesResult.AllowanceBreakdown.builder()
                .allowanceName("Transport Allowance")
                .section("10(14)")
                .received(received)
                .exempt(exempt)
                .taxable(taxable)
                .exemptionLimit(BigDecimal.ZERO)
                .explanation(explanation)
                .build();
    }

    /**
     * Calculate Telephone/Mobile Reimbursement (Section 10(14))
     */
    private Section10AllowancesResult.AllowanceBreakdown calculateTelephoneReimbursement(Section10AllowancesInput input) {
        BigDecimal received = input.getTelephoneReimbursement();
        
        // Telephone reimbursement is fully exempt if employer owns the phone
        // If reimbursement, generally treated as perquisite (taxable)
        // Here we assume employer-owned phone, so fully exempt
        BigDecimal exempt = received;
        BigDecimal taxable = BigDecimal.ZERO;

        String explanation = "Telephone/Mobile reimbursement is exempt if the phone is owned by the employer. " +
                "If it's a reimbursement for personal phone, it may be treated as a perquisite.";

        return Section10AllowancesResult.AllowanceBreakdown.builder()
                .allowanceName("Telephone/Mobile Reimbursement")
                .section("10(14)")
                .received(received)
                .exempt(exempt)
                .taxable(taxable)
                .exemptionLimit(null)
                .explanation(explanation)
                .build();
    }

    /**
     * Calculate Uniform Allowance (Section 10(14))
     */
    private Section10AllowancesResult.AllowanceBreakdown calculateUniform(Section10AllowancesInput input) {
        BigDecimal received = input.getUniformAllowance();
        
        // Fully exempt if uniform is required for employment
        BigDecimal exempt = received;
        BigDecimal taxable = BigDecimal.ZERO;

        String explanation = "Uniform allowance is fully exempt if wearing uniform is mandatory for employment.";

        return Section10AllowancesResult.AllowanceBreakdown.builder()
                .allowanceName("Uniform Allowance")
                .section("10(14)")
                .received(received)
                .exempt(exempt)
                .taxable(taxable)
                .exemptionLimit(null)
                .explanation(explanation)
                .build();
    }

    /**
     * Calculate Books and Periodicals (Section 10(14))
     */
    private Section10AllowancesResult.AllowanceBreakdown calculateBooks(Section10AllowancesInput input) {
        BigDecimal received = input.getBooksAndPeriodicals();
        
        // Fully exempt for professional purposes
        BigDecimal exempt = received;
        BigDecimal taxable = BigDecimal.ZERO;

        String explanation = "Books and periodicals allowance is fully exempt if used for professional purposes.";

        return Section10AllowancesResult.AllowanceBreakdown.builder()
                .allowanceName("Books and Periodicals")
                .section("10(14)")
                .received(received)
                .exempt(exempt)
                .taxable(taxable)
                .exemptionLimit(null)
                .explanation(explanation)
                .build();
    }

    /**
     * Calculate Helper Allowance (Section 10(14))
     */
    private Section10AllowancesResult.AllowanceBreakdown calculateHelper(Section10AllowancesInput input) {
        BigDecimal received = input.getHelperAllowance();
        
        // Fully exempt if helper is provided by employer
        BigDecimal exempt = received;
        BigDecimal taxable = BigDecimal.ZERO;

        String explanation = "Helper allowance is fully exempt if the helper is provided by the employer.";

        return Section10AllowancesResult.AllowanceBreakdown.builder()
                .allowanceName("Helper Allowance")
                .section("10(14)")
                .received(received)
                .exempt(exempt)
                .taxable(taxable)
                .exemptionLimit(null)
                .explanation(explanation)
                .build();
    }

    private String formatAmount(BigDecimal amount) {
        return String.format("%,d", amount.setScale(0, RoundingMode.HALF_UP).longValue());
    }
}

