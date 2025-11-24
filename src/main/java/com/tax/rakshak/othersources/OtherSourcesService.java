package com.tax.rakshak.othersources;

import com.tax.rakshak.othersources.dto.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for calculating income from other sources
 * Covers: Interest, Rental, Freelance, Lottery, Dividends, Gifts, etc.
 */
@Slf4j
@Service
public class OtherSourcesService {

    // Deduction limits
    private static final BigDecimal DEDUCTION_80TTA = new BigDecimal("10000");   // For <60 years
    private static final BigDecimal DEDUCTION_80TTB = new BigDecimal("50000");   // For >=60 years
    private static final BigDecimal STANDARD_DEDUCTION_RATE = new BigDecimal("30");
    private static final BigDecimal FAMILY_PENSION_DEDUCTION_RATE = new BigDecimal("33.33");
    private static final BigDecimal FAMILY_PENSION_MAX_DEDUCTION = new BigDecimal("15000");
    private static final BigDecimal GIFT_EXEMPTION_LIMIT = new BigDecimal("50000");
    private static final BigDecimal LOTTERY_TAX_RATE = new BigDecimal("30");
    private static final BigDecimal PRESUMPTIVE_INCOME_RATE = new BigDecimal("50");
    private static final BigDecimal PRESUMPTIVE_THRESHOLD = new BigDecimal("5000000"); // ₹50L

    /**
     * Calculate all other sources income
     */
    public OtherSourcesResult calculateOtherSourcesIncome(
            InterestIncomeInput interestInput,
            RentalIncomeInput rentalInput,
            FreelanceIncomeInput freelanceInput,
            LotteryWinningsInput lotteryInput,
            OtherIncomeInput otherInput) {

        log.info("Calculating income from other sources");

        // Interest income
        InterestResult interestResult = calculateInterestIncome(interestInput);

        // Rental income
        RentalResult rentalResult = calculateRentalIncome(rentalInput);

        // Freelance income
        FreelanceResult freelanceResult = calculateFreelanceIncome(freelanceInput);

        // Lottery/Winnings
        LotteryResult lotteryResult = calculateLotteryIncome(lotteryInput);

        // Other income (dividends, gifts, etc.)
        OtherResult otherResult = calculateOtherIncome(otherInput);

        // Total TDS
        BigDecimal totalTds = interestResult.tdsDeducted
                .add(freelanceResult.tdsDeducted)
                .add(lotteryResult.tdsDeducted)
                .add(otherResult.tdsDeducted);

        // Total taxable income (excluding agricultural)
        BigDecimal totalTaxable = interestResult.netIncome
                .add(rentalResult.netIncome)
                .add(freelanceResult.netIncome)
                .add(lotteryResult.netIncome)
                .add(otherResult.netIncome);

        // Total income (including agricultural for display)
        BigDecimal totalGross = totalTaxable.add(otherResult.agriculturalIncome);

        // Category breakdowns
        List<OtherSourcesResult.CategoryBreakdown> breakdowns = createBreakdowns(
                interestResult, rentalResult, freelanceResult, lotteryResult, otherResult);

        // Recommendations
        List<String> recommendations = generateRecommendations(
                interestResult, rentalResult, freelanceResult, lotteryResult, otherResult);

        List<String> warnings = generateWarnings(
                interestResult, rentalResult, freelanceResult, lotteryResult, otherResult);

        return OtherSourcesResult.builder()
                // Interest
                .totalInterestIncome(interestResult.totalInterest)
                .savingsAccountInterest(interestResult.savingsInterest)
                .fdInterest(interestResult.fdInterest)
                .deduction80TTA(interestResult.deduction80TTA)
                .deduction80TTB(interestResult.deduction80TTB)
                .netInterestIncome(interestResult.netIncome)
                // Rental
                .grossAnnualValue(rentalResult.grossAnnualValue)
                .municipalTaxes(rentalResult.municipalTaxes)
                .netAnnualValue(rentalResult.netAnnualValue)
                .standardDeduction(rentalResult.standardDeduction)
                .interestOnHomeLoan(rentalResult.interestOnLoan)
                .netRentalIncome(rentalResult.netIncome)
                // Freelance
                .freelanceReceipts(freelanceResult.totalReceipts)
                .usedPresumptiveTaxation(freelanceResult.usedPresumptive)
                .presumptiveIncome(freelanceResult.presumptiveIncome)
                .actualIncome(freelanceResult.actualIncome)
                .netFreelanceIncome(freelanceResult.netIncome)
                // Lottery
                .totalWinnings(lotteryResult.totalWinnings)
                .winningExpenses(lotteryResult.expenses)
                .netWinnings(lotteryResult.netIncome)
                .taxOnWinnings(lotteryResult.tax)
                // Other
                .totalDividends(otherResult.dividends)
                .totalGifts(otherResult.totalGifts)
                .exemptGifts(otherResult.exemptGifts)
                .taxableGifts(otherResult.taxableGifts)
                .familyPension(otherResult.familyPension)
                .familyPensionDeduction(otherResult.familyPensionDeduction)
                .netFamilyPension(otherResult.netFamilyPension)
                .directorFees(otherResult.directorFees)
                .miscellaneousIncome(otherResult.miscellaneous)
                .agriculturalIncome(otherResult.agriculturalIncome)
                // Totals
                .totalTdsDeducted(totalTds)
                .totalOtherSourcesIncome(totalGross)
                .totalTaxableIncome(totalTaxable)
                .categoryBreakdowns(breakdowns)
                .recommendations(recommendations)
                .warnings(warnings)
                .build();
    }

    /**
     * Calculate interest income with 80TTA/80TTB deduction
     */
    private InterestResult calculateInterestIncome(InterestIncomeInput input) {
        if (input == null || input.getInterestSources() == null) {
            return new InterestResult();
        }

        BigDecimal totalInterest = BigDecimal.ZERO;
        BigDecimal savingsInterest = BigDecimal.ZERO;
        BigDecimal fdInterest = BigDecimal.ZERO;
        BigDecimal tds = BigDecimal.ZERO;

        for (InterestIncomeInput.InterestSource source : input.getInterestSources()) {
            totalInterest = totalInterest.add(source.getInterestAmount());
            
            if (source.getInterestType() == InterestIncomeInput.InterestSource.InterestType.SAVINGS_ACCOUNT) {
                savingsInterest = savingsInterest.add(source.getInterestAmount());
            } else if (source.getInterestType() == InterestIncomeInput.InterestSource.InterestType.FIXED_DEPOSIT) {
                fdInterest = fdInterest.add(source.getInterestAmount());
            }
            
            if (source.getTdsDeducted() != null) {
                tds = tds.add(source.getTdsDeducted());
            }
        }

        // Deduction under 80TTA (for <60) or 80TTB (for >=60)
        BigDecimal deduction80TTA = BigDecimal.ZERO;
        BigDecimal deduction80TTB = BigDecimal.ZERO;

        if (input.getIsSeniorCitizen() != null && input.getIsSeniorCitizen()) {
            // 80TTB: ₹50,000 on all interest (savings + FD + deposits)
            deduction80TTB = totalInterest.min(DEDUCTION_80TTB);
        } else {
            // 80TTA: ₹10,000 on savings account interest only
            deduction80TTA = savingsInterest.min(DEDUCTION_80TTA);
        }

        BigDecimal totalDeduction = deduction80TTA.add(deduction80TTB);
        BigDecimal netIncome = totalInterest.subtract(totalDeduction);

        return InterestResult.builder()
                .totalInterest(totalInterest)
                .savingsInterest(savingsInterest)
                .fdInterest(fdInterest)
                .deduction80TTA(deduction80TTA)
                .deduction80TTB(deduction80TTB)
                .tdsDeducted(tds)
                .netIncome(netIncome.max(BigDecimal.ZERO))
                .build();
    }

    /**
     * Calculate rental income (House Property)
     */
    private RentalResult calculateRentalIncome(RentalIncomeInput input) {
        if (input == null || input.getProperties() == null) {
            return new RentalResult();
        }

        BigDecimal totalGav = BigDecimal.ZERO;
        BigDecimal totalMunicipalTax = BigDecimal.ZERO;
        BigDecimal totalStandardDeduction = BigDecimal.ZERO;
        BigDecimal totalInterest = BigDecimal.ZERO;

        for (RentalIncomeInput.PropertyRental property : input.getProperties()) {
            if (property.getIsSelfOccupied() != null && property.getIsSelfOccupied()) {
                // Self-occupied: rental income = 0
                continue;
            }

            BigDecimal annualRent = property.getAnnualRent() != null ? 
                    property.getAnnualRent() : BigDecimal.ZERO;
            BigDecimal unrecoverable = property.getUnrecoverableRent() != null ? 
                    property.getUnrecoverableRent() : BigDecimal.ZERO;

            // Gross Annual Value (GAV)
            BigDecimal gav = annualRent.subtract(unrecoverable);

            // Apply co-ownership percentage
            if (property.getOwnershipPercentage() != null) {
                gav = gav.multiply(property.getOwnershipPercentage())
                        .divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP);
            }

            // Municipal taxes paid
            BigDecimal municipalTax = property.getMunicipalTaxesPaid() != null ? 
                    property.getMunicipalTaxesPaid() : BigDecimal.ZERO;

            // Net Annual Value (NAV) = GAV - Municipal Tax
            BigDecimal nav = gav.subtract(municipalTax);

            // Standard deduction @ 30% of NAV
            BigDecimal standardDeduction = nav.multiply(STANDARD_DEDUCTION_RATE)
                    .divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP);

            // Interest on home loan (Section 24b)
            BigDecimal interest = property.getInterestOnHomeLoan() != null ? 
                    property.getInterestOnHomeLoan() : BigDecimal.ZERO;

            totalGav = totalGav.add(gav);
            totalMunicipalTax = totalMunicipalTax.add(municipalTax);
            totalStandardDeduction = totalStandardDeduction.add(standardDeduction);
            totalInterest = totalInterest.add(interest);
        }

        BigDecimal netAnnualValue = totalGav.subtract(totalMunicipalTax);
        BigDecimal netIncome = netAnnualValue
                .subtract(totalStandardDeduction)
                .subtract(totalInterest);

        return RentalResult.builder()
                .grossAnnualValue(totalGav)
                .municipalTaxes(totalMunicipalTax)
                .netAnnualValue(netAnnualValue)
                .standardDeduction(totalStandardDeduction)
                .interestOnLoan(totalInterest)
                .netIncome(netIncome) // Can be negative!
                .build();
    }

    /**
     * Calculate freelance income (presumptive or actual)
     */
    private FreelanceResult calculateFreelanceIncome(FreelanceIncomeInput input) {
        if (input == null) {
            return new FreelanceResult();
        }

        BigDecimal receipts = input.getTotalReceipts() != null ? 
                input.getTotalReceipts() : BigDecimal.ZERO;
        BigDecimal tds = input.getTdsDeducted() != null ? 
                input.getTdsDeducted() : BigDecimal.ZERO;

        boolean usePresumptive = false;
        BigDecimal presumptiveIncome = BigDecimal.ZERO;
        BigDecimal actualIncome = BigDecimal.ZERO;

        // Check if eligible for presumptive (Section 44ADA)
        boolean eligibleForPresumptive = receipts.compareTo(PRESUMPTIVE_THRESHOLD) <= 0;

        if (eligibleForPresumptive && 
            (input.getUsePresumptiveTaxation() == null || input.getUsePresumptiveTaxation())) {
            // Presumptive: 50% of receipts
            usePresumptive = true;
            presumptiveIncome = receipts.multiply(PRESUMPTIVE_INCOME_RATE)
                    .divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP);
        } else {
            // Actual method
            BigDecimal expenses = input.getActualExpenses() != null ? 
                    input.getActualExpenses() : BigDecimal.ZERO;
            BigDecimal depreciation = input.getDepreciation() != null ? 
                    input.getDepreciation() : BigDecimal.ZERO;
            actualIncome = receipts.subtract(expenses).subtract(depreciation);
        }

        BigDecimal netIncome = usePresumptive ? presumptiveIncome : actualIncome;

        return FreelanceResult.builder()
                .totalReceipts(receipts)
                .usedPresumptive(usePresumptive)
                .presumptiveIncome(presumptiveIncome)
                .actualIncome(actualIncome)
                .tdsDeducted(tds)
                .netIncome(netIncome.max(BigDecimal.ZERO))
                .build();
    }

    /**
     * Calculate lottery/winnings (flat 30% tax)
     */
    private LotteryResult calculateLotteryIncome(LotteryWinningsInput input) {
        if (input == null || input.getWinnings() == null) {
            return new LotteryResult();
        }

        BigDecimal totalWinnings = BigDecimal.ZERO;
        BigDecimal totalExpenses = BigDecimal.ZERO;
        BigDecimal tds = BigDecimal.ZERO;

        for (LotteryWinningsInput.WinningEntry winning : input.getWinnings()) {
            totalWinnings = totalWinnings.add(winning.getWinningAmount());
            
            if (winning.getExpenseIncurred() != null) {
                totalExpenses = totalExpenses.add(winning.getExpenseIncurred());
            }
            
            if (winning.getTdsDeducted() != null) {
                tds = tds.add(winning.getTdsDeducted());
            }
        }

        BigDecimal netWinnings = totalWinnings.subtract(totalExpenses);
        BigDecimal tax = netWinnings.multiply(LOTTERY_TAX_RATE)
                .divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP);

        return LotteryResult.builder()
                .totalWinnings(totalWinnings)
                .expenses(totalExpenses)
                .netIncome(netWinnings.max(BigDecimal.ZERO))
                .tax(tax)
                .tdsDeducted(tds)
                .build();
    }

    /**
     * Calculate other income (dividends, gifts, family pension, etc.)
     */
    private OtherResult calculateOtherIncome(OtherIncomeInput input) {
        if (input == null) {
            return new OtherResult();
        }

        // Dividends
        BigDecimal dividends = BigDecimal.ZERO;
        BigDecimal dividendTds = BigDecimal.ZERO;
        if (input.getDividends() != null) {
            for (OtherIncomeInput.DividendEntry dividend : input.getDividends()) {
                dividends = dividends.add(dividend.getDividendAmount());
                if (dividend.getTdsDeducted() != null) {
                    dividendTds = dividendTds.add(dividend.getTdsDeducted());
                }
            }
        }

        // Gifts
        BigDecimal totalGifts = BigDecimal.ZERO;
        BigDecimal exemptGifts = BigDecimal.ZERO;
        if (input.getGifts() != null) {
            for (OtherIncomeInput.GiftEntry gift : input.getGifts()) {
                totalGifts = totalGifts.add(gift.getGiftValue());
                
                if (gift.getIsFromRelative() != null && gift.getIsFromRelative()) {
                    exemptGifts = exemptGifts.add(gift.getGiftValue());
                }
            }
        }
        BigDecimal taxableGifts = totalGifts.subtract(exemptGifts);
        // Only taxable if exceeds ₹50,000
        if (taxableGifts.compareTo(GIFT_EXEMPTION_LIMIT) <= 0) {
            taxableGifts = BigDecimal.ZERO;
        }

        // Family pension
        BigDecimal familyPension = input.getFamilyPension() != null ? 
                input.getFamilyPension() : BigDecimal.ZERO;
        BigDecimal familyPensionDeduction = familyPension
                .multiply(FAMILY_PENSION_DEDUCTION_RATE)
                .divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP)
                .min(FAMILY_PENSION_MAX_DEDUCTION);
        BigDecimal netFamilyPension = familyPension.subtract(familyPensionDeduction);

        // Director fees
        BigDecimal directorFees = input.getDirectorFees() != null ? 
                input.getDirectorFees() : BigDecimal.ZERO;

        // Miscellaneous
        BigDecimal miscellaneous = BigDecimal.ZERO;
        BigDecimal miscTds = BigDecimal.ZERO;
        if (input.getMiscellaneous() != null) {
            for (OtherIncomeInput.MiscellaneousEntry misc : input.getMiscellaneous()) {
                miscellaneous = miscellaneous.add(misc.getAmount());
                if (misc.getTdsDeducted() != null) {
                    miscTds = miscTds.add(misc.getTdsDeducted());
                }
            }
        }

        // Agricultural income (exempt)
        BigDecimal agricultural = input.getAgriculturalIncome() != null ? 
                input.getAgriculturalIncome() : BigDecimal.ZERO;

        BigDecimal totalTds = dividendTds.add(miscTds);
        BigDecimal netIncome = dividends.add(taxableGifts).add(netFamilyPension)
                .add(directorFees).add(miscellaneous);

        return OtherResult.builder()
                .dividends(dividends)
                .totalGifts(totalGifts)
                .exemptGifts(exemptGifts)
                .taxableGifts(taxableGifts)
                .familyPension(familyPension)
                .familyPensionDeduction(familyPensionDeduction)
                .netFamilyPension(netFamilyPension)
                .directorFees(directorFees)
                .miscellaneous(miscellaneous)
                .agriculturalIncome(agricultural)
                .tdsDeducted(totalTds)
                .netIncome(netIncome)
                .build();
    }

    private List<OtherSourcesResult.CategoryBreakdown> createBreakdowns(
            InterestResult interest, RentalResult rental, FreelanceResult freelance,
            LotteryResult lottery, OtherResult other) {
        
        List<OtherSourcesResult.CategoryBreakdown> breakdowns = new ArrayList<>();

        breakdowns.add(OtherSourcesResult.CategoryBreakdown.builder()
                .category("Interest Income")
                .grossIncome(interest.totalInterest)
                .deductions(interest.deduction80TTA.add(interest.deduction80TTB))
                .netIncome(interest.netIncome)
                .tds(interest.tdsDeducted)
                .taxTreatment("Added to total income, taxed at slab rate")
                .build());

        breakdowns.add(OtherSourcesResult.CategoryBreakdown.builder()
                .category("House Property (Rental)")
                .grossIncome(rental.grossAnnualValue)
                .deductions(rental.municipalTaxes.add(rental.standardDeduction).add(rental.interestOnLoan))
                .netIncome(rental.netIncome)
                .tds(BigDecimal.ZERO)
                .taxTreatment("Added to total income, can be negative")
                .build());

        breakdowns.add(OtherSourcesResult.CategoryBreakdown.builder()
                .category("Freelance/Professional")
                .grossIncome(freelance.totalReceipts)
                .deductions(freelance.usedPresumptive ? 
                        freelance.totalReceipts.subtract(freelance.presumptiveIncome) : 
                        freelance.totalReceipts.subtract(freelance.actualIncome))
                .netIncome(freelance.netIncome)
                .tds(freelance.tdsDeducted)
                .taxTreatment(freelance.usedPresumptive ? 
                        "Presumptive (50%)" : "Actual expenses")
                .build());

        breakdowns.add(OtherSourcesResult.CategoryBreakdown.builder()
                .category("Lottery/Winnings")
                .grossIncome(lottery.totalWinnings)
                .deductions(lottery.expenses)
                .netIncome(lottery.netIncome)
                .tds(lottery.tdsDeducted)
                .taxTreatment("Taxed separately @ 30%, no deductions")
                .build());

        breakdowns.add(OtherSourcesResult.CategoryBreakdown.builder()
                .category("Other Income")
                .grossIncome(other.dividends.add(other.totalGifts).add(other.familyPension)
                        .add(other.directorFees).add(other.miscellaneous))
                .deductions(other.exemptGifts.add(other.familyPensionDeduction))
                .netIncome(other.netIncome)
                .tds(other.tdsDeducted)
                .taxTreatment("Added to total income, taxed at slab rate")
                .build());

        return breakdowns;
    }

    private List<String> generateRecommendations(InterestResult interest, RentalResult rental,
                                                 FreelanceResult freelance, LotteryResult lottery,
                                                 OtherResult other) {
        List<String> recommendations = new ArrayList<>();

        if (interest.deduction80TTA.compareTo(BigDecimal.ZERO) > 0) {
            recommendations.add(String.format(
                    "💡 Claimed 80TTA deduction of ₹%s on savings interest",
                    formatAmount(interest.deduction80TTA)
            ));
        }

        if (interest.deduction80TTB.compareTo(BigDecimal.ZERO) > 0) {
            recommendations.add(String.format(
                    "💡 Claimed 80TTB deduction of ₹%s (senior citizen benefit)",
                    formatAmount(interest.deduction80TTB)
            ));
        }

        if (rental.netIncome.compareTo(BigDecimal.ZERO) < 0) {
            recommendations.add(String.format(
                    "💡 House property loss of ₹%s can be set off against other income",
                    formatAmount(rental.netIncome.abs())
            ));
        }

        if (freelance.usedPresumptive) {
            recommendations.add("💡 Using presumptive taxation (Section 44ADA) @ 50% - No need to maintain books");
        }

        if (freelance.totalReceipts.compareTo(PRESUMPTIVE_THRESHOLD) > 0) {
            recommendations.add("⚠️ Receipts exceed ₹50L - Must maintain books of accounts");
        }

        return recommendations;
    }

    private List<String> generateWarnings(InterestResult interest, RentalResult rental,
                                          FreelanceResult freelance, LotteryResult lottery,
                                          OtherResult other) {
        List<String> warnings = new ArrayList<>();

        if (lottery.netIncome.compareTo(BigDecimal.ZERO) > 0) {
            warnings.add(String.format(
                    "⚠️ Lottery winnings of ₹%s taxed separately @ 30%% (₹%s tax)",
                    formatAmount(lottery.netIncome), formatAmount(lottery.tax)
            ));
        }

        if (other.taxableGifts.compareTo(BigDecimal.ZERO) > 0) {
            warnings.add(String.format(
                    "⚠️ Gifts from non-relatives (₹%s) are taxable",
                    formatAmount(other.taxableGifts)
            ));
        }

        if (other.agriculturalIncome.compareTo(BigDecimal.ZERO) > 0) {
            warnings.add(String.format(
                    "⚠️ Agricultural income (₹%s) is exempt but affects tax rate calculation",
                    formatAmount(other.agriculturalIncome)
            ));
        }

        return warnings;
    }

    private String formatAmount(BigDecimal amount) {
        return String.format("%,d", amount.setScale(0, RoundingMode.HALF_UP).longValue());
    }

    // Internal result classes
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    private static class InterestResult {
        private BigDecimal totalInterest = BigDecimal.ZERO;
        private BigDecimal savingsInterest = BigDecimal.ZERO;
        private BigDecimal fdInterest = BigDecimal.ZERO;
        private BigDecimal deduction80TTA = BigDecimal.ZERO;
        private BigDecimal deduction80TTB = BigDecimal.ZERO;
        private BigDecimal tdsDeducted = BigDecimal.ZERO;
        private BigDecimal netIncome = BigDecimal.ZERO;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    private static class RentalResult {
        private BigDecimal grossAnnualValue = BigDecimal.ZERO;
        private BigDecimal municipalTaxes = BigDecimal.ZERO;
        private BigDecimal netAnnualValue = BigDecimal.ZERO;
        private BigDecimal standardDeduction = BigDecimal.ZERO;
        private BigDecimal interestOnLoan = BigDecimal.ZERO;
        private BigDecimal netIncome = BigDecimal.ZERO;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    private static class FreelanceResult {
        private BigDecimal totalReceipts = BigDecimal.ZERO;
        private Boolean usedPresumptive = false;
        private BigDecimal presumptiveIncome = BigDecimal.ZERO;
        private BigDecimal actualIncome = BigDecimal.ZERO;
        private BigDecimal tdsDeducted = BigDecimal.ZERO;
        private BigDecimal netIncome = BigDecimal.ZERO;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    private static class LotteryResult {
        private BigDecimal totalWinnings = BigDecimal.ZERO;
        private BigDecimal expenses = BigDecimal.ZERO;
        private BigDecimal netIncome = BigDecimal.ZERO;
        private BigDecimal tax = BigDecimal.ZERO;
        private BigDecimal tdsDeducted = BigDecimal.ZERO;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    private static class OtherResult {
        private BigDecimal dividends = BigDecimal.ZERO;
        private BigDecimal totalGifts = BigDecimal.ZERO;
        private BigDecimal exemptGifts = BigDecimal.ZERO;
        private BigDecimal taxableGifts = BigDecimal.ZERO;
        private BigDecimal familyPension = BigDecimal.ZERO;
        private BigDecimal familyPensionDeduction = BigDecimal.ZERO;
        private BigDecimal netFamilyPension = BigDecimal.ZERO;
        private BigDecimal directorFees = BigDecimal.ZERO;
        private BigDecimal miscellaneous = BigDecimal.ZERO;
        private BigDecimal agriculturalIncome = BigDecimal.ZERO;
        private BigDecimal tdsDeducted = BigDecimal.ZERO;
        private BigDecimal netIncome = BigDecimal.ZERO;
    }
}

