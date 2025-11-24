package com.tax.rakshak.deductions;

import com.tax.rakshak.deductions.dto.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for calculating all deductions under Chapter VI-A
 * Covers AY 2025-26 and AY 2026-27
 */
@Slf4j
@Service
public class DeductionsChapterVIAService {

    // Limits for AY 2025-26 and 2026-27
    private static final BigDecimal LIMIT_80C = new BigDecimal("150000");
    private static final BigDecimal LIMIT_80CCD1B = new BigDecimal("50000");
    private static final BigDecimal LIMIT_80D_SELF_BELOW_60 = new BigDecimal("25000");
    private static final BigDecimal LIMIT_80D_SELF_SENIOR = new BigDecimal("50000");
    private static final BigDecimal LIMIT_80D_PARENTS_BELOW_60 = new BigDecimal("25000");
    private static final BigDecimal LIMIT_80D_PARENTS_SENIOR = new BigDecimal("50000");
    private static final BigDecimal LIMIT_80D_PREVENTIVE_CHECKUP = new BigDecimal("5000");
    private static final BigDecimal LIMIT_80DD_NORMAL = new BigDecimal("75000");
    private static final BigDecimal LIMIT_80DD_SEVERE = new BigDecimal("125000");
    private static final BigDecimal LIMIT_80DDB_BELOW_60 = new BigDecimal("40000");
    private static final BigDecimal LIMIT_80DDB_SENIOR = new BigDecimal("100000");
    private static final BigDecimal LIMIT_80EEA = new BigDecimal("150000");
    private static final BigDecimal LIMIT_80EEB = new BigDecimal("150000");
    private static final BigDecimal LIMIT_80TTA = new BigDecimal("10000");
    private static final BigDecimal LIMIT_80TTB = new BigDecimal("50000");
    private static final BigDecimal LIMIT_80U_NORMAL = new BigDecimal("75000");
    private static final BigDecimal LIMIT_80U_SEVERE = new BigDecimal("125000");

    /**
     * Calculate all Chapter VI-A deductions
     */
    public ChapterVIAResult calculateDeductions(ChapterVIAInput input) {
        log.info("Calculating Chapter VI-A deductions for AY: {}", input.getAssessmentYear());

        List<ChapterVIAResult.DeductionBreakdown> breakdowns = new ArrayList<>();
        BigDecimal totalInvested = BigDecimal.ZERO;
        BigDecimal totalAllowed = BigDecimal.ZERO;

        // 1. Section 80C (max ₹1,50,000)
        if (input.getSection80C() != null) {
            var result = calculate80C(input.getSection80C());
            breakdowns.add(result);
            totalInvested = totalInvested.add(result.getClaimed());
            totalAllowed = totalAllowed.add(result.getAllowed());
        }

        // 2. Section 80CCD(1B) - Additional NPS (max ₹50,000, over and above 80C)
        if (input.getSection80CCD1B() != null && input.getSection80CCD1B().compareTo(BigDecimal.ZERO) > 0) {
            var result = calculate80CCD1B(input.getSection80CCD1B());
            breakdowns.add(result);
            totalInvested = totalInvested.add(result.getClaimed());
            totalAllowed = totalAllowed.add(result.getAllowed());
        }

        // 3. Section 80CCD(2) - Employer NPS contribution
        if (input.getSection80CCD2() != null && input.getSection80CCD2().compareTo(BigDecimal.ZERO) > 0) {
            var result = calculate80CCD2(input.getSection80CCD2(), input.getBasicSalary());
            breakdowns.add(result);
            totalInvested = totalInvested.add(result.getClaimed());
            totalAllowed = totalAllowed.add(result.getAllowed());
        }

        // 4. Section 80D - Health insurance
        if (input.getSection80D() != null) {
            var result = calculate80D(input.getSection80D());
            breakdowns.add(result);
            totalInvested = totalInvested.add(result.getClaimed());
            totalAllowed = totalAllowed.add(result.getAllowed());
        }

        // 5. Section 80DD - Disabled dependent
        if (input.getSection80DD() != null && input.getSection80DD().compareTo(BigDecimal.ZERO) > 0) {
            var result = calculate80DD(input.getDisabilityLevel());
            breakdowns.add(result);
            totalAllowed = totalAllowed.add(result.getAllowed());
        }

        // 6. Section 80DDB - Medical treatment
        if (input.getSection80DDB() != null && input.getSection80DDB().compareTo(BigDecimal.ZERO) > 0) {
            var result = calculate80DDB(input.getSection80DDB(), input.getPatientAge());
            breakdowns.add(result);
            totalInvested = totalInvested.add(result.getClaimed());
            totalAllowed = totalAllowed.add(result.getAllowed());
        }

        // 7. Section 80E - Education loan interest (no limit)
        if (input.getSection80E() != null && input.getSection80E().compareTo(BigDecimal.ZERO) > 0) {
            var result = calculate80E(input.getSection80E());
            breakdowns.add(result);
            totalInvested = totalInvested.add(result.getClaimed());
            totalAllowed = totalAllowed.add(result.getAllowed());
        }

        // 8. Section 80EEA - Affordable housing loan
        if (input.getSection80EEA() != null && input.getSection80EEA().compareTo(BigDecimal.ZERO) > 0) {
            var result = calculate80EEA(input.getSection80EEA());
            breakdowns.add(result);
            totalInvested = totalInvested.add(result.getClaimed());
            totalAllowed = totalAllowed.add(result.getAllowed());
        }

        // 9. Section 80EEB - Electric vehicle loan
        if (input.getSection80EEB() != null && input.getSection80EEB().compareTo(BigDecimal.ZERO) > 0) {
            var result = calculate80EEB(input.getSection80EEB());
            breakdowns.add(result);
            totalInvested = totalInvested.add(result.getClaimed());
            totalAllowed = totalAllowed.add(result.getAllowed());
        }

        // 10. Section 80G - Donations
        BigDecimal section80GTotal = BigDecimal.ZERO;
        if (input.getSection80G100Percent() != null && input.getSection80G100Percent().compareTo(BigDecimal.ZERO) > 0) {
            var result = calculate80G(input.getSection80G100Percent(), 100);
            breakdowns.add(result);
            totalInvested = totalInvested.add(result.getClaimed());
            totalAllowed = totalAllowed.add(result.getAllowed());
            section80GTotal = section80GTotal.add(result.getAllowed());
        }
        if (input.getSection80G50Percent() != null && input.getSection80G50Percent().compareTo(BigDecimal.ZERO) > 0) {
            var result = calculate80G(input.getSection80G50Percent(), 50);
            breakdowns.add(result);
            totalInvested = totalInvested.add(result.getClaimed());
            totalAllowed = totalAllowed.add(result.getAllowed());
            section80GTotal = section80GTotal.add(result.getAllowed());
        }

        // 11. Section 80GG - Rent paid (when no HRA)
        if (input.getSection80GG() != null && input.getSection80GG().compareTo(BigDecimal.ZERO) > 0) {
            var result = calculate80GG(input.getRentPaid(), input.getTotalIncome());
            breakdowns.add(result);
            totalInvested = totalInvested.add(result.getClaimed());
            totalAllowed = totalAllowed.add(result.getAllowed());
        }

        // 12. Section 80TTA - Savings interest (below 60 years)
        if (input.getSection80TTA() != null && input.getSection80TTA().compareTo(BigDecimal.ZERO) > 0 
                && input.getTaxpayerAge() != null && input.getTaxpayerAge() < 60) {
            var result = calculate80TTA(input.getSection80TTA());
            breakdowns.add(result);
            totalInvested = totalInvested.add(result.getClaimed());
            totalAllowed = totalAllowed.add(result.getAllowed());
        }

        // 13. Section 80TTB - Interest on deposits (senior citizens)
        if (input.getSection80TTB() != null && input.getSection80TTB().compareTo(BigDecimal.ZERO) > 0
                && input.getTaxpayerAge() != null && input.getTaxpayerAge() >= 60) {
            var result = calculate80TTB(input.getSection80TTB());
            breakdowns.add(result);
            totalInvested = totalInvested.add(result.getClaimed());
            totalAllowed = totalAllowed.add(result.getAllowed());
        }

        // 14. Section 80U - Self disability
        if (input.getSection80U() != null && input.getSection80U().compareTo(BigDecimal.ZERO) > 0) {
            var result = calculate80U(input.getSelfDisabilityLevel());
            breakdowns.add(result);
            totalAllowed = totalAllowed.add(result.getAllowed());
        }

        // Generate summary and recommendations
        String summary = generateSummary(totalInvested, totalAllowed);
        List<String> recommendations = generateRecommendations(input, breakdowns);
        List<String> warnings = generateWarnings(breakdowns);

        BigDecimal totalExceeded = totalInvested.subtract(totalAllowed);

        log.info("Total deductions: Invested=₹{}, Allowed=₹{}", totalInvested, totalAllowed);

        return ChapterVIAResult.builder()
                .assessmentYear(input.getAssessmentYear())
                .totalInvested(totalInvested)
                .totalDeductionsAllowed(totalAllowed)
                .totalExceededAmount(totalExceeded)
                .deductionBreakdowns(breakdowns)
                .summary(summary)
                .recommendations(recommendations)
                .warnings(warnings)
                .build();
    }

    /**
     * Calculate Section 80C deduction
     */
    private ChapterVIAResult.DeductionBreakdown calculate80C(Section80CInput input) {
        BigDecimal claimed = input.getTotalInvestments();
        BigDecimal allowed = claimed.min(LIMIT_80C);
        BigDecimal exceeded = claimed.subtract(allowed).max(BigDecimal.ZERO);

        String explanation = String.format(
                "Section 80C covers investments in PPF, ELSS, LIC, EPF, NSC, Tax-Saving FDs, " +
                "Home Loan Principal, Tuition Fees, etc. Maximum deduction allowed: ₹%s. " +
                "Your investments: ₹%s, Allowed: ₹%s",
                formatAmount(LIMIT_80C), formatAmount(claimed), formatAmount(allowed)
        );

        return ChapterVIAResult.DeductionBreakdown.builder()
                .section("80C")
                .description("Investments (PPF, ELSS, LIC, EPF, NSC, etc.)")
                .claimed(claimed)
                .allowed(allowed)
                .exceeded(exceeded)
                .limit(LIMIT_80C)
                .explanation(explanation)
                .isFullyUtilized(allowed.compareTo(LIMIT_80C) == 0)
                .build();
    }

    /**
     * Calculate Section 80CCD(1B) - Additional NPS
     */
    private ChapterVIAResult.DeductionBreakdown calculate80CCD1B(BigDecimal npsContribution) {
        BigDecimal allowed = npsContribution.min(LIMIT_80CCD1B);
        BigDecimal exceeded = npsContribution.subtract(allowed).max(BigDecimal.ZERO);

        String explanation = String.format(
                "Section 80CCD(1B) provides additional deduction of up to ₹%s for NPS contribution, " +
                "over and above the ₹1.5 lakh limit under Section 80C. Your contribution: ₹%s, Allowed: ₹%s",
                formatAmount(LIMIT_80CCD1B), formatAmount(npsContribution), formatAmount(allowed)
        );

        return ChapterVIAResult.DeductionBreakdown.builder()
                .section("80CCD(1B)")
                .description("Additional NPS contribution (over and above 80C)")
                .claimed(npsContribution)
                .allowed(allowed)
                .exceeded(exceeded)
                .limit(LIMIT_80CCD1B)
                .explanation(explanation)
                .isFullyUtilized(allowed.compareTo(LIMIT_80CCD1B) == 0)
                .build();
    }

    /**
     * Calculate Section 80CCD(2) - Employer NPS contribution
     */
    private ChapterVIAResult.DeductionBreakdown calculate80CCD2(BigDecimal employerContribution, BigDecimal basicSalary) {
        // Limit: 10% of basic + DA (or 14% for central government employees)
        BigDecimal limit = basicSalary != null ? 
                basicSalary.multiply(new BigDecimal("0.10")) : new BigDecimal("999999999");
        
        BigDecimal allowed = employerContribution.min(limit);
        BigDecimal exceeded = employerContribution.subtract(allowed).max(BigDecimal.ZERO);

        String explanation = String.format(
                "Section 80CCD(2) allows deduction for employer's NPS contribution up to 10%% of basic + DA. " +
                "Contribution: ₹%s, Limit: ₹%s, Allowed: ₹%s",
                formatAmount(employerContribution), formatAmount(limit), formatAmount(allowed)
        );

        return ChapterVIAResult.DeductionBreakdown.builder()
                .section("80CCD(2)")
                .description("Employer NPS contribution (10% of basic salary)")
                .claimed(employerContribution)
                .allowed(allowed)
                .exceeded(exceeded)
                .limit(limit)
                .explanation(explanation)
                .isFullyUtilized(allowed.compareTo(limit) == 0)
                .build();
    }

    /**
     * Calculate Section 80D - Health insurance
     */
    private ChapterVIAResult.DeductionBreakdown calculate80D(Section80DInput input) {
        BigDecimal totalClaimed = input.getTotalPremiums();
        BigDecimal totalAllowed = BigDecimal.ZERO;

        // Self and family
        if (input.getSelfAndFamilyPremium() != null) {
            BigDecimal limit = input.getSelfAgeCategory() == Section80DInput.AgeCategory.SENIOR_60_AND_ABOVE ?
                    LIMIT_80D_SELF_SENIOR : LIMIT_80D_SELF_BELOW_60;
            totalAllowed = totalAllowed.add(input.getSelfAndFamilyPremium().min(limit));
        }

        // Parents
        if (input.getParentsPremium() != null) {
            BigDecimal limit = input.getParentsAgeCategory() == Section80DInput.AgeCategory.SENIOR_60_AND_ABOVE ?
                    LIMIT_80D_PARENTS_SENIOR : LIMIT_80D_PARENTS_BELOW_60;
            totalAllowed = totalAllowed.add(input.getParentsPremium().min(limit));
        }

        // Preventive health checkup (within overall limit, max ₹5,000)
        if (input.getPreventiveHealthCheckup() != null) {
            totalAllowed = totalAllowed.add(input.getPreventiveHealthCheckup().min(LIMIT_80D_PREVENTIVE_CHECKUP));
        }

        // Medical expenditure for senior parents (within ₹50,000 limit)
        if (input.getMedicalExpenditureSeniorParents() != null) {
            totalAllowed = totalAllowed.add(input.getMedicalExpenditureSeniorParents().min(LIMIT_80D_PARENTS_SENIOR));
        }

        BigDecimal exceeded = totalClaimed.subtract(totalAllowed).max(BigDecimal.ZERO);

        String explanation = String.format(
                "Section 80D allows deduction for health insurance premiums: " +
                "₹25,000/₹50,000 for self & family, ₹25,000/₹50,000 for parents " +
                "(senior citizen limits are higher). Preventive health checkup: ₹5,000. " +
                "Total claimed: ₹%s, Allowed: ₹%s",
                formatAmount(totalClaimed), formatAmount(totalAllowed)
        );

        return ChapterVIAResult.DeductionBreakdown.builder()
                .section("80D")
                .description("Health insurance premiums")
                .claimed(totalClaimed)
                .allowed(totalAllowed)
                .exceeded(exceeded)
                .limit(LIMIT_80D_SELF_SENIOR.add(LIMIT_80D_PARENTS_SENIOR))
                .explanation(explanation)
                .isFullyUtilized(false)
                .build();
    }

    /**
     * Calculate Section 80DD - Disabled dependent
     */
    private ChapterVIAResult.DeductionBreakdown calculate80DD(ChapterVIAInput.DisabilityLevel level) {
        BigDecimal allowed = level == ChapterVIAInput.DisabilityLevel.SEVERE ?
                LIMIT_80DD_SEVERE : LIMIT_80DD_NORMAL;

        String explanation = String.format(
                "Section 80DD provides deduction for maintenance of disabled dependent: " +
                "₹75,000 for 40-79%% disability, ₹1,25,000 for 80%% and above. " +
                "Your deduction: ₹%s (%s)",
                formatAmount(allowed), level.getDescription()
        );

        return ChapterVIAResult.DeductionBreakdown.builder()
                .section("80DD")
                .description("Disabled dependent maintenance")
                .claimed(allowed)
                .allowed(allowed)
                .exceeded(BigDecimal.ZERO)
                .limit(allowed)
                .explanation(explanation)
                .isFullyUtilized(true)
                .build();
    }

    /**
     * Calculate Section 80DDB - Medical treatment
     */
    private ChapterVIAResult.DeductionBreakdown calculate80DDB(BigDecimal expenses, Section80DInput.AgeCategory age) {
        BigDecimal limit = age == Section80DInput.AgeCategory.SENIOR_60_AND_ABOVE ?
                LIMIT_80DDB_SENIOR : LIMIT_80DDB_BELOW_60;
        
        BigDecimal allowed = expenses.min(limit);
        BigDecimal exceeded = expenses.subtract(allowed).max(BigDecimal.ZERO);

        String explanation = String.format(
                "Section 80DDB allows deduction for medical treatment of specified diseases: " +
                "₹40,000 (below 60 years), ₹1,00,000 (senior citizens). " +
                "Expenses: ₹%s, Allowed: ₹%s",
                formatAmount(expenses), formatAmount(allowed)
        );

        return ChapterVIAResult.DeductionBreakdown.builder()
                .section("80DDB")
                .description("Medical treatment for specified diseases")
                .claimed(expenses)
                .allowed(allowed)
                .exceeded(exceeded)
                .limit(limit)
                .explanation(explanation)
                .isFullyUtilized(allowed.compareTo(limit) == 0)
                .build();
    }

    /**
     * Calculate Section 80E - Education loan interest
     */
    private ChapterVIAResult.DeductionBreakdown calculate80E(BigDecimal interest) {
        String explanation = "Section 80E allows full deduction for interest paid on education loan " +
                "(for higher education of self, spouse, children). No upper limit. Maximum benefit for 8 years.";

        return ChapterVIAResult.DeductionBreakdown.builder()
                .section("80E")
                .description("Education loan interest (no limit)")
                .claimed(interest)
                .allowed(interest)
                .exceeded(BigDecimal.ZERO)
                .limit(null)
                .explanation(explanation)
                .isFullyUtilized(true)
                .build();
    }

    /**
     * Calculate Section 80EEA - Affordable housing loan
     */
    private ChapterVIAResult.DeductionBreakdown calculate80EEA(BigDecimal interest) {
        BigDecimal allowed = interest.min(LIMIT_80EEA);
        BigDecimal exceeded = interest.subtract(allowed).max(BigDecimal.ZERO);

        String explanation = String.format(
                "Section 80EEA provides additional deduction of up to ₹%s for interest on " +
                "affordable housing loan (sanctioned between 01-Apr-2019 to 31-Mar-2022). " +
                "Interest: ₹%s, Allowed: ₹%s",
                formatAmount(LIMIT_80EEA), formatAmount(interest), formatAmount(allowed)
        );

        return ChapterVIAResult.DeductionBreakdown.builder()
                .section("80EEA")
                .description("Affordable housing loan interest")
                .claimed(interest)
                .allowed(allowed)
                .exceeded(exceeded)
                .limit(LIMIT_80EEA)
                .explanation(explanation)
                .isFullyUtilized(allowed.compareTo(LIMIT_80EEA) == 0)
                .build();
    }

    /**
     * Calculate Section 80EEB - Electric vehicle loan
     */
    private ChapterVIAResult.DeductionBreakdown calculate80EEB(BigDecimal interest) {
        BigDecimal allowed = interest.min(LIMIT_80EEB);
        BigDecimal exceeded = interest.subtract(allowed).max(BigDecimal.ZERO);

        String explanation = String.format(
                "Section 80EEB provides deduction of up to ₹%s for interest on " +
                "electric vehicle loan (sanctioned between 01-Apr-2019 to 31-Mar-2023). " +
                "Interest: ₹%s, Allowed: ₹%s",
                formatAmount(LIMIT_80EEB), formatAmount(interest), formatAmount(allowed)
        );

        return ChapterVIAResult.DeductionBreakdown.builder()
                .section("80EEB")
                .description("Electric vehicle loan interest")
                .claimed(interest)
                .allowed(allowed)
                .exceeded(exceeded)
                .limit(LIMIT_80EEB)
                .explanation(explanation)
                .isFullyUtilized(allowed.compareTo(LIMIT_80EEB) == 0)
                .build();
    }

    /**
     * Calculate Section 80G - Donations
     */
    private ChapterVIAResult.DeductionBreakdown calculate80G(BigDecimal donation, int percentage) {
        BigDecimal allowed = donation.multiply(new BigDecimal(percentage))
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        String explanation = String.format(
                "Section 80G allows %d%% deduction for eligible donations. " +
                "Donation: ₹%s, Deduction: ₹%s",
                percentage, formatAmount(donation), formatAmount(allowed)
        );

        return ChapterVIAResult.DeductionBreakdown.builder()
                .section("80G")
                .description(String.format("Donations (%d%% deduction)", percentage))
                .claimed(donation)
                .allowed(allowed)
                .exceeded(BigDecimal.ZERO)
                .limit(null)
                .explanation(explanation)
                .isFullyUtilized(true)
                .build();
    }

    /**
     * Calculate Section 80GG - Rent paid
     */
    private ChapterVIAResult.DeductionBreakdown calculate80GG(BigDecimal rentPaid, BigDecimal totalIncome) {
        // 80GG = Minimum of:
        // 1. Rent paid - 10% of total income
        // 2. ₹5,000 per month (₹60,000 per year)
        // 3. 25% of total income

        BigDecimal tenPercentIncome = totalIncome.multiply(new BigDecimal("0.10"));
        BigDecimal condition1 = rentPaid.subtract(tenPercentIncome).max(BigDecimal.ZERO);
        BigDecimal condition2 = new BigDecimal("60000");
        BigDecimal condition3 = totalIncome.multiply(new BigDecimal("0.25"));

        BigDecimal allowed = condition1.min(condition2).min(condition3);

        String explanation = String.format(
                "Section 80GG allows rent deduction when HRA not received: " +
                "Minimum of (Rent - 10%% income, ₹60,000, 25%% income). Allowed: ₹%s",
                formatAmount(allowed)
        );

        return ChapterVIAResult.DeductionBreakdown.builder()
                .section("80GG")
                .description("Rent paid (when no HRA received)")
                .claimed(rentPaid)
                .allowed(allowed)
                .exceeded(rentPaid.subtract(allowed))
                .limit(condition2)
                .explanation(explanation)
                .isFullyUtilized(false)
                .build();
    }

    /**
     * Calculate Section 80TTA - Savings interest
     */
    private ChapterVIAResult.DeductionBreakdown calculate80TTA(BigDecimal interest) {
        BigDecimal allowed = interest.min(LIMIT_80TTA);
        BigDecimal exceeded = interest.subtract(allowed).max(BigDecimal.ZERO);

        String explanation = String.format(
                "Section 80TTA allows deduction of up to ₹%s for interest on savings accounts " +
                "(for individuals below 60 years). Interest: ₹%s, Allowed: ₹%s",
                formatAmount(LIMIT_80TTA), formatAmount(interest), formatAmount(allowed)
        );

        return ChapterVIAResult.DeductionBreakdown.builder()
                .section("80TTA")
                .description("Savings account interest (below 60 years)")
                .claimed(interest)
                .allowed(allowed)
                .exceeded(exceeded)
                .limit(LIMIT_80TTA)
                .explanation(explanation)
                .isFullyUtilized(allowed.compareTo(LIMIT_80TTA) == 0)
                .build();
    }

    /**
     * Calculate Section 80TTB - Interest on deposits (senior citizens)
     */
    private ChapterVIAResult.DeductionBreakdown calculate80TTB(BigDecimal interest) {
        BigDecimal allowed = interest.min(LIMIT_80TTB);
        BigDecimal exceeded = interest.subtract(allowed).max(BigDecimal.ZERO);

        String explanation = String.format(
                "Section 80TTB allows deduction of up to ₹%s for interest on deposits " +
                "(savings, FD, RD) for senior citizens (60 years and above). " +
                "Interest: ₹%s, Allowed: ₹%s",
                formatAmount(LIMIT_80TTB), formatAmount(interest), formatAmount(allowed)
        );

        return ChapterVIAResult.DeductionBreakdown.builder()
                .section("80TTB")
                .description("Interest on deposits (senior citizens)")
                .claimed(interest)
                .allowed(allowed)
                .exceeded(exceeded)
                .limit(LIMIT_80TTB)
                .explanation(explanation)
                .isFullyUtilized(allowed.compareTo(LIMIT_80TTB) == 0)
                .build();
    }

    /**
     * Calculate Section 80U - Self disability
     */
    private ChapterVIAResult.DeductionBreakdown calculate80U(ChapterVIAInput.DisabilityLevel level) {
        BigDecimal allowed = level == ChapterVIAInput.DisabilityLevel.SEVERE ?
                LIMIT_80U_SEVERE : LIMIT_80U_NORMAL;

        String explanation = String.format(
                "Section 80U provides deduction for persons with disability: " +
                "₹75,000 for 40-79%% disability, ₹1,25,000 for 80%% and above. " +
                "Your deduction: ₹%s (%s)",
                formatAmount(allowed), level.getDescription()
        );

        return ChapterVIAResult.DeductionBreakdown.builder()
                .section("80U")
                .description("Self disability deduction")
                .claimed(allowed)
                .allowed(allowed)
                .exceeded(BigDecimal.ZERO)
                .limit(allowed)
                .explanation(explanation)
                .isFullyUtilized(true)
                .build();
    }

    /**
     * Generate summary
     */
    private String generateSummary(BigDecimal totalInvested, BigDecimal totalAllowed) {
        BigDecimal taxSavings = totalAllowed.multiply(new BigDecimal("30"))
                .divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP);

        return String.format(
                "Chapter VI-A Deductions Summary:\n" +
                "• Total Invested/Claimed: ₹%s\n" +
                "• Total Deductions Allowed: ₹%s\n" +
                "• Estimated Tax Savings (30%% bracket): ₹%s\n\n" +
                "✅ You're utilizing Chapter VI-A deductions effectively!",
                formatAmount(totalInvested),
                formatAmount(totalAllowed),
                formatAmount(taxSavings)
        );
    }

    /**
     * Generate recommendations
     */
    private List<String> generateRecommendations(ChapterVIAInput input, 
                                                  List<ChapterVIAResult.DeductionBreakdown> breakdowns) {
        List<String> recommendations = new ArrayList<>();

        // Check 80C utilization
        var section80C = breakdowns.stream()
                .filter(b -> b.getSection().equals("80C"))
                .findFirst();
        
        if (section80C.isPresent() && !section80C.get().getIsFullyUtilized()) {
            BigDecimal remaining = LIMIT_80C.subtract(section80C.get().getAllowed());
            recommendations.add(String.format(
                    "💡 You can invest ₹%s more in 80C to maximize your deduction (current: ₹%s/₹%s)",
                    formatAmount(remaining),
                    formatAmount(section80C.get().getAllowed()),
                    formatAmount(LIMIT_80C)
            ));
        }

        // Check 80CCD(1B)
        if (input.getSection80CCD1B() == null || input.getSection80CCD1B().compareTo(LIMIT_80CCD1B) < 0) {
            recommendations.add("💡 Consider additional NPS investment under 80CCD(1B) for ₹50,000 extra deduction");
        }

        // Check 80D
        if (input.getSection80D() == null || input.getSection80D().getTotalPremiums().compareTo(BigDecimal.ZERO) == 0) {
            recommendations.add("💡 Health insurance premiums (80D) can save up to ₹1,00,000 in deductions");
        }

        return recommendations;
    }

    /**
     * Generate warnings
     */
    private List<String> generateWarnings(List<ChapterVIAResult.DeductionBreakdown> breakdowns) {
        List<String> warnings = new ArrayList<>();

        for (var breakdown : breakdowns) {
            if (breakdown.getExceeded().compareTo(BigDecimal.ZERO) > 0) {
                warnings.add(String.format(
                        "⚠️ %s: Exceeded limit by ₹%s (claimed ₹%s, allowed ₹%s)",
                        breakdown.getSection(),
                        formatAmount(breakdown.getExceeded()),
                        formatAmount(breakdown.getClaimed()),
                        formatAmount(breakdown.getAllowed())
                ));
            }
        }

        return warnings;
    }

    private String formatAmount(BigDecimal amount) {
        return String.format("%,d", amount.setScale(0, RoundingMode.HALF_UP).longValue());
    }
}

