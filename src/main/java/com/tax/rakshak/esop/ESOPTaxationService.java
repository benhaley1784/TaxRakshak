package com.tax.rakshak.esop;

import com.tax.rakshak.esop.dto.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for ESOP/RSU taxation
 * 
 * Double taxation:
 * 1. At vest: Taxed as salary/perquisite (at marginal rate)
 * 2. At sale: Taxed as capital gains (15% STCG / 12.5% LTCG)
 * 
 * Cost basis for capital gains = FMV at vest (already taxed)
 * Holding period starts from vest date (not grant date)
 */
@Slf4j
@Service
public class ESOPTaxationService {

    private static final int EQUITY_LONG_TERM_DAYS = 365; // 12 months
    private static final BigDecimal STCG_RATE = new BigDecimal("15");
    private static final BigDecimal LTCG_RATE = new BigDecimal("12.5");
    private static final BigDecimal LTCG_EXEMPTION = new BigDecimal("125000");

    /**
     * Calculate ESOP/RSU taxation
     */
    public ESOPSummary calculateESOPTax(List<VestingEvent> vestingEvents,
                                        List<SaleEvent> saleEvents,
                                        BigDecimal marginalTaxRate,
                                        String financialYear) {
        log.info("Calculating ESOP tax for {} vesting events and {} sales", 
                vestingEvents.size(), saleEvents.size());

        // Match sales with vesting events (FIFO)
        List<ESOPTaxCalculation> calculations = matchVestingWithSales(vestingEvents, saleEvents, marginalTaxRate);

        // Calculate summaries
        BigDecimal totalPerquisiteValue = vestingEvents.stream()
                .map(VestingEvent::getPerquisiteValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal foreignTaxOnVesting = vestingEvents.stream()
                .map(v -> v.getTaxWithheldForeign() != null ? v.getTaxWithheldForeign() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Perquisite tax (at marginal rate)
        BigDecimal totalPerquisiteTax = totalPerquisiteValue.multiply(marginalTaxRate)
                .divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP);

        // Capital gains summary
        BigDecimal totalSaleProceeds = calculations.stream()
                .map(c -> c.getSalePrice().multiply(new BigDecimal(c.getUnits())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCapitalGains = calculations.stream()
                .map(ESOPTaxCalculation::getCapitalGain)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal stcgAmount = calculations.stream()
                .filter(c -> !c.getIsLongTerm())
                .map(ESOPTaxCalculation::getCapitalGain)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal ltcgAmount = calculations.stream()
                .filter(ESOPTaxCalculation::getIsLongTerm)
                .map(ESOPTaxCalculation::getCapitalGain)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCapitalGainsTax = calculations.stream()
                .map(ESOPTaxCalculation::getCapitalGainsTax)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal foreignTaxOnSale = calculations.stream()
                .map(ESOPTaxCalculation::getForeignTaxAtSale)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Total foreign tax
        BigDecimal totalForeignTax = foreignTaxOnVesting.add(foreignTaxOnSale);

        // Total Indian tax
        BigDecimal totalIndianTax = totalPerquisiteTax.add(totalCapitalGainsTax);

        // Foreign tax credit calculation
        BigDecimal foreignTaxCreditAvailable = totalForeignTax;
        // Credit limited to Indian tax on foreign income
        BigDecimal foreignTaxCreditClaimed = foreignTaxCreditAvailable.min(totalIndianTax);

        // DTAA relief (if applicable)
        boolean dtaaApplicable = checkDTAAApplicability(vestingEvents);
        String dtaaCountry = getDTAACountry(vestingEvents);
        BigDecimal dtaaRelief = calculateDTAARelief(totalIndianTax, totalForeignTax, dtaaApplicable);

        // Net tax payable
        BigDecimal netTaxPayable = totalIndianTax.subtract(foreignTaxCreditClaimed).subtract(dtaaRelief);

        // Company-wise summary
        List<ESOPSummary.CompanyWiseSummary> companyWise = generateCompanyWiseSummary(calculations);

        // Form 67
        Form67Data form67 = generateForm67(vestingEvents, calculations, financialYear);

        // Recommendations
        List<String> recommendations = generateRecommendations(calculations, totalForeignTax);
        List<String> warnings = generateWarnings(calculations);

        int totalVested = vestingEvents.stream().mapToInt(VestingEvent::getVestedUnits).sum();
        int totalSold = saleEvents.stream().mapToInt(SaleEvent::getSoldUnits).sum();

        String assessmentYear = getAssessmentYear(financialYear);

        return ESOPSummary.builder()
                .financialYear(financialYear)
                .assessmentYear(assessmentYear)
                .allTransactions(calculations)
                .totalVestedUnits(totalVested)
                .totalPerquisiteValue(totalPerquisiteValue)
                .totalPerquisiteTax(totalPerquisiteTax)
                .foreignTaxOnVesting(foreignTaxOnVesting)
                .totalSoldUnits(totalSold)
                .totalSaleProceeds(totalSaleProceeds)
                .totalCapitalGains(totalCapitalGains)
                .stcgAmount(stcgAmount)
                .ltcgAmount(ltcgAmount)
                .totalCapitalGainsTax(totalCapitalGainsTax)
                .foreignTaxOnSale(foreignTaxOnSale)
                .totalGrossIncome(totalPerquisiteValue.add(totalCapitalGains))
                .totalIndianTaxLiability(totalIndianTax)
                .totalForeignTaxPaid(totalForeignTax)
                .foreignTaxCreditAvailable(foreignTaxCreditAvailable)
                .foreignTaxCreditClaimed(foreignTaxCreditClaimed)
                .dtaaApplicable(dtaaApplicable)
                .dtaaCountry(dtaaCountry)
                .dtaaRelief(dtaaRelief)
                .netTaxPayable(netTaxPayable.max(BigDecimal.ZERO))
                .companyWiseSummaries(companyWise)
                .form67Data(form67)
                .recommendations(recommendations)
                .warnings(warnings)
                .build();
    }

    /**
     * Match vesting events with sales (FIFO)
     */
    private List<ESOPTaxCalculation> matchVestingWithSales(List<VestingEvent> vestingEvents,
                                                           List<SaleEvent> saleEvents,
                                                           BigDecimal marginalTaxRate) {
        List<ESOPTaxCalculation> calculations = new ArrayList<>();

        // Group by company
        Map<String, Queue<VestingEvent>> vestQueue = new HashMap<>();
        for (VestingEvent vest : vestingEvents.stream()
                .sorted(Comparator.comparing(VestingEvent::getVestDate))
                .collect(Collectors.toList())) {
            vestQueue.computeIfAbsent(vest.getCompany(), k -> new LinkedList<>()).add(vest);
        }

        // Match sales with vesting (FIFO)
        for (SaleEvent sale : saleEvents.stream()
                .sorted(Comparator.comparing(SaleEvent::getSaleDate))
                .collect(Collectors.toList())) {
            
            Queue<VestingEvent> vests = vestQueue.get(sale.getCompany());
            if (vests == null || vests.isEmpty()) {
                log.warn("No matching vest for sale: {}", sale.getCompany());
                continue;
            }

            int remainingUnits = sale.getSoldUnits();

            while (remainingUnits > 0 && !vests.isEmpty()) {
                VestingEvent vest = vests.peek();
                
                int unitsToMatch = Math.min(remainingUnits, vest.getVestedUnits());

                ESOPTaxCalculation calc = calculateTax(vest, sale, unitsToMatch, marginalTaxRate);
                calculations.add(calc);

                remainingUnits -= unitsToMatch;
                
                // Update vest quantity
                vest.setVestedUnits(vest.getVestedUnits() - unitsToMatch);
                if (vest.getVestedUnits() == 0) {
                    vests.poll();
                }
            }
        }

        return calculations;
    }

    /**
     * Calculate tax for matched vest and sale
     */
    private ESOPTaxCalculation calculateTax(VestingEvent vest, SaleEvent sale, int units, 
                                           BigDecimal marginalTaxRate) {
        // First taxation: At vest (Perquisite)
        BigDecimal perquisitePerShare = vest.getPerquisiteValue().divide(
                new BigDecimal(vest.getVestedUnits()), 2, RoundingMode.HALF_UP);
        BigDecimal perquisiteValue = perquisitePerShare.multiply(new BigDecimal(units));
        BigDecimal perquisiteTax = perquisiteValue.multiply(marginalTaxRate)
                .divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP);

        BigDecimal foreignTaxAtVest = vest.getTaxWithheldForeign() != null ?
                vest.getTaxWithheldForeign().multiply(new BigDecimal(units))
                        .divide(new BigDecimal(vest.getVestedUnits()), 2, RoundingMode.HALF_UP) :
                BigDecimal.ZERO;

        // Cost basis for capital gains = FMV at vest (already taxed as perquisite)
        BigDecimal costBasis = vest.getFmvInINR();

        // Second taxation: At sale (Capital Gains)
        long holdingDays = ChronoUnit.DAYS.between(vest.getVestDate(), sale.getSaleDate());
        boolean isLongTerm = holdingDays >= EQUITY_LONG_TERM_DAYS;

        BigDecimal saleProceeds = sale.getSalePriceInINR().multiply(new BigDecimal(units));
        BigDecimal capitalGain = saleProceeds.subtract(costBasis.multiply(new BigDecimal(units)));

        BigDecimal cgTaxRate = isLongTerm ? LTCG_RATE : STCG_RATE;
        
        // For LTCG, apply exemption of ₹1.25L
        BigDecimal taxableGain = capitalGain;
        if (isLongTerm && capitalGain.compareTo(LTCG_EXEMPTION) > 0) {
            taxableGain = capitalGain.subtract(LTCG_EXEMPTION);
        }
        
        BigDecimal cgTax = taxableGain.multiply(cgTaxRate).divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP);

        BigDecimal foreignTaxAtSale = sale.getForeignTaxOnSale() != null ?
                sale.getForeignTaxOnSale().multiply(new BigDecimal(units))
                        .divide(new BigDecimal(sale.getSoldUnits()), 2, RoundingMode.HALF_UP) :
                BigDecimal.ZERO;

        // Foreign tax credit
        BigDecimal totalForeignTax = foreignTaxAtVest.add(foreignTaxAtSale);
        BigDecimal totalIndianTax = perquisiteTax.add(cgTax);
        BigDecimal foreignTaxCredit = totalForeignTax.min(totalIndianTax);

        // DTAA
        boolean dtaa = vest.getForeignTaxCountry() != null;
        BigDecimal dtaaRelief = dtaa ? calculateDTAARelief(totalIndianTax, totalForeignTax, true) : BigDecimal.ZERO;

        BigDecimal netTax = totalIndianTax.subtract(foreignTaxCredit).subtract(dtaaRelief);

        String explanation = generateDoubleTaxExplanation(perquisiteValue, perquisiteTax, 
                capitalGain, cgTax, costBasis, vest.getFmvInINR());

        String ftcExplanation = generateFTCExplanation(totalForeignTax, foreignTaxCredit, vest.getForeignTaxCountry());

        return ESOPTaxCalculation.builder()
                .grantId(vest.getGrantId())
                .company(vest.getCompany())
                .vestDate(vest.getVestDate())
                .units(units)
                .fmvAtVest(vest.getFmvInINR())
                .exercisePrice(vest.getExercisePrice())
                .perquisiteValue(perquisiteValue)
                .perquisiteTaxRate(marginalTaxRate)
                .perquisiteTax(perquisiteTax)
                .foreignTaxAtVest(foreignTaxAtVest)
                .saleDate(sale.getSaleDate())
                .salePrice(sale.getSalePriceInINR())
                .holdingDays(holdingDays)
                .holdingPeriod(formatHoldingPeriod(holdingDays))
                .costBasis(costBasis)
                .isLongTerm(isLongTerm)
                .capitalGain(capitalGain)
                .capitalGainsTaxRate(cgTaxRate)
                .capitalGainsTax(cgTax)
                .foreignTaxAtSale(foreignTaxAtSale)
                .totalGrossIncome(perquisiteValue.add(capitalGain))
                .totalIndianTax(totalIndianTax)
                .totalForeignTax(totalForeignTax)
                .foreignTaxCreditAvailable(totalForeignTax)
                .foreignTaxCreditClaimed(foreignTaxCredit)
                .dtaaApplicable(dtaa)
                .dtaaCountry(vest.getForeignTaxCountry())
                .dtaaRelief(dtaaRelief)
                .netTaxPayable(netTax.max(BigDecimal.ZERO))
                .doubleTaxationExplanation(explanation)
                .foreignTaxCreditExplanation(ftcExplanation)
                .build();
    }

    /**
     * Generate Form 67 data
     */
    private Form67Data generateForm67(List<VestingEvent> vestingEvents, 
                                      List<ESOPTaxCalculation> calculations,
                                      String financialYear) {
        // Get first foreign country (assuming single country for simplicity)
        String foreignCountry = vestingEvents.stream()
                .filter(v -> v.getForeignTaxCountry() != null)
                .map(VestingEvent::getForeignTaxCountry)
                .findFirst()
                .orElse("United States");

        BigDecimal totalForeignTax = calculations.stream()
                .map(ESOPTaxCalculation::getTotalForeignTax)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalForeignIncome = calculations.stream()
                .map(ESOPTaxCalculation::getTotalGrossIncome)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalIndianTax = calculations.stream()
                .map(ESOPTaxCalculation::getTotalIndianTax)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal creditAllowed = totalForeignTax.min(totalIndianTax);

        List<Form67Data.ForeignIncomeDetail> incomeDetails = Arrays.asList(
                Form67Data.ForeignIncomeDetail.builder()
                        .natureOfIncome("Salary - ESOP/RSU Perquisite")
                        .taxPayerStatus("Resident")
                        .foreignIncomeAmount(calculations.stream()
                                .map(ESOPTaxCalculation::getPerquisiteValue)
                                .reduce(BigDecimal.ZERO, BigDecimal::add))
                        .foreignTaxPaid(calculations.stream()
                                .map(ESOPTaxCalculation::getForeignTaxAtVest)
                                .reduce(BigDecimal.ZERO, BigDecimal::add))
                        .taxPaymentProof("Form W-2 / Payslip")
                        .build(),
                Form67Data.ForeignIncomeDetail.builder()
                        .natureOfIncome("Capital Gains - ESOP/RSU Sale")
                        .taxPayerStatus("Resident")
                        .foreignIncomeAmount(calculations.stream()
                                .map(ESOPTaxCalculation::getCapitalGain)
                                .reduce(BigDecimal.ZERO, BigDecimal::add))
                        .foreignTaxPaid(calculations.stream()
                                .map(ESOPTaxCalculation::getForeignTaxAtSale)
                                .reduce(BigDecimal.ZERO, BigDecimal::add))
                        .taxPaymentProof("Form 1099-B / Broker Statement")
                        .build()
        );

        return Form67Data.builder()
                .assessmentYear(getAssessmentYear(financialYear))
                .countryName(foreignCountry)
                .countryCode(getCountryCode(foreignCountry))
                .dtaaApplicable(true)
                .dtaaArticle("Article 15 (Employment Income)")
                .foreignIncomes(incomeDetails)
                .totalForeignIncome(totalForeignIncome)
                .totalForeignTaxPaid(totalForeignTax)
                .totalIndianTaxOnForeignIncome(totalIndianTax)
                .foreignTaxCreditAllowed(creditAllowed)
                .build();
    }

    private boolean checkDTAAApplicability(List<VestingEvent> vestingEvents) {
        return vestingEvents.stream().anyMatch(v -> v.getForeignTaxCountry() != null);
    }

    private String getDTAACountry(List<VestingEvent> vestingEvents) {
        return vestingEvents.stream()
                .filter(v -> v.getForeignTaxCountry() != null)
                .map(VestingEvent::getForeignTaxCountry)
                .findFirst()
                .orElse(null);
    }

    private BigDecimal calculateDTAARelief(BigDecimal indianTax, BigDecimal foreignTax, boolean applicable) {
        if (!applicable) return BigDecimal.ZERO;
        // Simplified: DTAA relief = lower of foreign tax or Indian tax
        return foreignTax.min(indianTax);
    }

    private List<ESOPSummary.CompanyWiseSummary> generateCompanyWiseSummary(List<ESOPTaxCalculation> calculations) {
        Map<String, List<ESOPTaxCalculation>> byCompany = calculations.stream()
                .collect(Collectors.groupingBy(ESOPTaxCalculation::getCompany));

        return byCompany.entrySet().stream()
                .map(entry -> {
                    String company = entry.getKey();
                    List<ESOPTaxCalculation> companyCalcs = entry.getValue();

                    return ESOPSummary.CompanyWiseSummary.builder()
                            .company(company)
                            .vestedUnits(companyCalcs.stream().mapToInt(ESOPTaxCalculation::getUnits).sum())
                            .soldUnits(companyCalcs.stream().mapToInt(ESOPTaxCalculation::getUnits).sum())
                            .perquisiteIncome(companyCalcs.stream()
                                    .map(ESOPTaxCalculation::getPerquisiteValue)
                                    .reduce(BigDecimal.ZERO, BigDecimal::add))
                            .capitalGains(companyCalcs.stream()
                                    .map(ESOPTaxCalculation::getCapitalGain)
                                    .reduce(BigDecimal.ZERO, BigDecimal::add))
                            .totalTax(companyCalcs.stream()
                                    .map(ESOPTaxCalculation::getTotalIndianTax)
                                    .reduce(BigDecimal.ZERO, BigDecimal::add))
                            .foreignTaxCredit(companyCalcs.stream()
                                    .map(ESOPTaxCalculation::getForeignTaxCreditClaimed)
                                    .reduce(BigDecimal.ZERO, BigDecimal::add))
                            .build();
                })
                .collect(Collectors.toList());
    }

    private List<String> generateRecommendations(List<ESOPTaxCalculation> calculations, BigDecimal totalForeignTax) {
        List<String> recommendations = new ArrayList<>();

        if (totalForeignTax.compareTo(BigDecimal.ZERO) > 0) {
            recommendations.add(String.format(
                    "💡 File Form 67 to claim foreign tax credit of ₹%s",
                    formatAmount(totalForeignTax)
            ));
            recommendations.add("💡 Attach Form W-2 and 1099-B from US employer/broker");
        }

        long ltcgCount = calculations.stream().filter(ESOPTaxCalculation::getIsLongTerm).count();
        if (ltcgCount > 0) {
            recommendations.add(String.format(
                    "💡 %d transactions qualified for LTCG (12.5%% vs 15%% STCG)",
                    ltcgCount
            ));
        }

        recommendations.add("💡 Maintain all vesting and sale documents for 7 years");
        recommendations.add("💡 Consider tax-loss harvesting on other investments to offset gains");

        return recommendations;
    }

    private List<String> generateWarnings(List<ESOPTaxCalculation> calculations) {
        List<String> warnings = new ArrayList<>();

        warnings.add("⚠️ RSUs/ESOPs are taxed TWICE: once at vest (as salary) and again at sale (as capital gains)");
        warnings.add("⚠️ Cost basis for capital gains is FMV at vest, NOT grant price");
        warnings.add("⚠️ Holding period starts from vest date, NOT grant date");

        long highTaxCount = calculations.stream()
                .filter(c -> c.getNetTaxPayable().compareTo(new BigDecimal("100000")) > 0)
                .count();

        if (highTaxCount > 0) {
            warnings.add(String.format(
                    "⚠️ %d transactions with high tax liability (>₹1L). Plan quarterly advance tax",
                    highTaxCount
            ));
        }

        return warnings;
    }

    private String generateDoubleTaxExplanation(BigDecimal perqValue, BigDecimal perqTax,
                                                BigDecimal cgGain, BigDecimal cgTax,
                                                BigDecimal costBasis, BigDecimal fmv) {
        return String.format(
                "Double Taxation:\n\n" +
                "1st Tax (At Vest - Salary Income):\n" +
                "   Perquisite Value: ₹%s\n" +
                "   Tax: ₹%s\n\n" +
                "2nd Tax (At Sale - Capital Gains):\n" +
                "   Cost Basis: ₹%s (FMV at vest)\n" +
                "   Capital Gain: ₹%s\n" +
                "   Tax: ₹%s\n\n" +
                "Note: Cost basis is FMV at vest (already taxed), not grant price!",
                formatAmount(perqValue), formatAmount(perqTax),
                formatAmount(costBasis), formatAmount(cgGain), formatAmount(cgTax)
        );
    }

    private String generateFTCExplanation(BigDecimal foreignTax, BigDecimal credit, String country) {
        return String.format(
                "Foreign Tax Credit (Form 67):\n\n" +
                "Tax paid in %s: ₹%s\n" +
                "Credit available in India: ₹%s\n\n" +
                "DTAA benefit: India-US treaty allows credit for tax paid in US.\n" +
                "Credit limited to lower of foreign tax or Indian tax on same income.",
                country != null ? country : "foreign country",
                formatAmount(foreignTax), formatAmount(credit)
        );
    }

    private String formatHoldingPeriod(long days) {
        long years = days / 365;
        long months = (days % 365) / 30;
        return String.format("%d years %d months", years, months);
    }

    private String getAssessmentYear(String financialYear) {
        String[] parts = financialYear.split("-");
        int startYear = Integer.parseInt("20" + parts[0]);
        return String.format("%d-%s", startYear + 1, parts[1]);
    }

    private String getCountryCode(String country) {
        if (country != null && country.contains("United States")) return "US";
        return "XX";
    }

    private String formatAmount(BigDecimal amount) {
        return String.format("%,d", amount.setScale(0, RoundingMode.HALF_UP).longValue());
    }
}

