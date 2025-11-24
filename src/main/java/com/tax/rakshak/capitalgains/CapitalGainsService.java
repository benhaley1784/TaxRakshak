package com.tax.rakshak.capitalgains;

import com.tax.rakshak.capitalgains.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for calculating capital gains with FIFO matching
 * Handles STCG (15%), LTCG (12.5% above ₹1.25L), grandfathering
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CapitalGainsService {

    private static final LocalDate GRANDFATHERING_DATE = LocalDate.of(2018, 1, 31);
    private static final int EQUITY_LONG_TERM_DAYS = 365; // 12 months

    /**
     * Calculate capital gains from transactions
     */
    public CapitalGainsSummary calculateCapitalGains(List<TradeTransaction> transactions, 
                                                     String financialYear) {
        log.info("Calculating capital gains for {} transactions", transactions.size());

        // Separate buy and sell transactions
        List<TradeTransaction> buyTransactions = transactions.stream()
                .filter(t -> t.getTransactionType() == TradeTransaction.TransactionType.BUY)
                .sorted(Comparator.comparing(TradeTransaction::getTradeDate))
                .collect(Collectors.toList());

        List<TradeTransaction> sellTransactions = transactions.stream()
                .filter(t -> t.getTransactionType() == TradeTransaction.TransactionType.SELL)
                .sorted(Comparator.comparing(TradeTransaction::getTradeDate))
                .collect(Collectors.toList());

        // Match sell with buy using FIFO
        List<CapitalGainCalculation> capitalGains = matchTransactionsFIFO(buyTransactions, sellTransactions);

        // Separate STCG and LTCG
        List<CapitalGainCalculation> stcgList = capitalGains.stream()
                .filter(cg -> cg.getGainType() == CapitalGainCalculation.GainType.SHORT_TERM)
                .collect(Collectors.toList());

        List<CapitalGainCalculation> ltcgList = capitalGains.stream()
                .filter(cg -> cg.getGainType() == CapitalGainCalculation.GainType.LONG_TERM)
                .collect(Collectors.toList());

        // Calculate summaries
        BigDecimal totalStcgGains = stcgList.stream()
                .filter(CapitalGainCalculation::isGain)
                .map(CapitalGainCalculation::getCapitalGain)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalStcgLosses = stcgList.stream()
                .filter(CapitalGainCalculation::isLoss)
                .map(CapitalGainCalculation::getCapitalLoss)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalLtcgGains = ltcgList.stream()
                .filter(CapitalGainCalculation::isGain)
                .map(CapitalGainCalculation::getCapitalGain)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalLtcgLosses = ltcgList.stream()
                .filter(CapitalGainCalculation::isLoss)
                .map(CapitalGainCalculation::getCapitalLoss)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Net gains
        BigDecimal netStcg = totalStcgGains.subtract(totalStcgLosses);
        BigDecimal netLtcg = totalLtcgGains.subtract(totalLtcgLosses);

        // LTCG exemption (₹1.25 lakh)
        BigDecimal ltcgExemption = netLtcg.compareTo(new BigDecimal("125000")) > 0 ?
                new BigDecimal("125000") : netLtcg;
        BigDecimal taxableLtcg = netLtcg.subtract(ltcgExemption).max(BigDecimal.ZERO);

        // Calculate tax
        BigDecimal stcgTax = netStcg.multiply(new BigDecimal("0.15"))
                .setScale(0, RoundingMode.HALF_UP);
        BigDecimal ltcgTax = taxableLtcg.multiply(new BigDecimal("0.125"))
                .setScale(0, RoundingMode.HALF_UP);

        // STT summary
        BigDecimal totalSttPaid = capitalGains.stream()
                .map(cg -> cg.getSttPaid() != null ? cg.getSttPaid() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Grandfathering summary
        long grandfatheredCount = capitalGains.stream()
                .filter(cg -> cg.getIsGrandfathered() != null && cg.getIsGrandfathered())
                .count();

        BigDecimal grandfatheringBenefit = capitalGains.stream()
                .filter(cg -> cg.getIsGrandfathered() != null && cg.getIsGrandfathered())
                .filter(cg -> cg.getGrandfatheredCost() != null)
                .map(cg -> cg.getGrandfatheredCost().subtract(cg.getTotalCost()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Total turnover
        BigDecimal totalTurnover = sellTransactions.stream()
                .map(t -> t.getAmount() != null ? t.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Recommendations
        List<String> recommendations = generateRecommendations(netStcg, netLtcg, taxableLtcg);
        List<String> warnings = generateWarnings(capitalGains);

        String assessmentYear = getAssessmentYear(financialYear);

        return CapitalGainsSummary.builder()
                .financialYear(financialYear)
                .assessmentYear(assessmentYear)
                .totalBuyTransactions(buyTransactions.size())
                .totalSellTransactions(sellTransactions.size())
                .totalTurnover(totalTurnover)
                .stcgTransactions(stcgList)
                .totalStcgGains(totalStcgGains)
                .totalStcgLosses(totalStcgLosses)
                .netStcg(netStcg)
                .stcgTax(stcgTax)
                .ltcgTransactions(ltcgList)
                .totalLtcgGains(totalLtcgGains)
                .totalLtcgLosses(totalLtcgLosses)
                .netLtcg(netLtcg)
                .ltcgExemption(ltcgExemption)
                .taxableLtcg(taxableLtcg)
                .ltcgTax(ltcgTax)
                .totalCapitalGains(totalStcgGains.add(totalLtcgGains))
                .totalCapitalLosses(totalStcgLosses.add(totalLtcgLosses))
                .netCapitalGains(netStcg.add(netLtcg))
                .totalTax(stcgTax.add(ltcgTax))
                .totalSttPaid(totalSttPaid)
                .grandfatheredTransactions((int) grandfatheredCount)
                .grandfatheringBenefit(grandfatheringBenefit)
                .recommendations(recommendations)
                .warnings(warnings)
                .build();
    }

    /**
     * Match sell transactions with buy transactions using FIFO
     */
    private List<CapitalGainCalculation> matchTransactionsFIFO(List<TradeTransaction> buyTransactions,
                                                                List<TradeTransaction> sellTransactions) {
        List<CapitalGainCalculation> capitalGains = new ArrayList<>();

        // Group by symbol
        Map<String, Queue<TradeTransaction>> buyQueue = new HashMap<>();
        for (TradeTransaction buy : buyTransactions) {
            buyQueue.computeIfAbsent(buy.getTradingSymbol(), k -> new LinkedList<>()).add(buy);
        }

        // Match sells with buys (FIFO)
        for (TradeTransaction sell : sellTransactions) {
            Queue<TradeTransaction> buys = buyQueue.get(sell.getTradingSymbol());
            if (buys == null || buys.isEmpty()) {
                log.warn("No matching buy for sell: {}", sell.getTradingSymbol());
                continue;
            }

            int remainingQty = sell.getQuantity();

            while (remainingQty > 0 && !buys.isEmpty()) {
                TradeTransaction buy = buys.peek();
                
                int qtyToMatch = Math.min(remainingQty, buy.getQuantity());

                CapitalGainCalculation cg = calculateGain(buy, sell, qtyToMatch);
                capitalGains.add(cg);

                remainingQty -= qtyToMatch;
                
                // Update buy quantity
                buy.setQuantity(buy.getQuantity() - qtyToMatch);
                if (buy.getQuantity() == 0) {
                    buys.poll(); // Remove fully matched buy
                }
            }
        }

        return capitalGains;
    }

    /**
     * Calculate capital gain for a matched transaction
     */
    private CapitalGainCalculation calculateGain(TradeTransaction buy, TradeTransaction sell, int quantity) {
        // Calculate proportional amounts
        BigDecimal buyProportion = new BigDecimal(quantity).divide(new BigDecimal(buy.getQuantity()), 10, RoundingMode.HALF_UP);
        BigDecimal sellProportion = new BigDecimal(quantity).divide(new BigDecimal(sell.getQuantity()), 10, RoundingMode.HALF_UP);

        BigDecimal buyAmount = buy.getAmount().multiply(buyProportion);
        BigDecimal buyCharges = (buy.getTotalCharges() != null ? buy.getTotalCharges() : BigDecimal.ZERO).multiply(buyProportion);
        BigDecimal totalCost = buyAmount.add(buyCharges);

        BigDecimal sellAmount = sell.getAmount().multiply(sellProportion);
        BigDecimal sellCharges = (sell.getTotalCharges() != null ? sell.getTotalCharges() : BigDecimal.ZERO).multiply(sellProportion);
        BigDecimal totalSaleValue = sellAmount.subtract(sellCharges);

        // Holding period
        long holdingDays = ChronoUnit.DAYS.between(buy.getTradeDate(), sell.getTradeDate());
        boolean isLongTerm = holdingDays >= EQUITY_LONG_TERM_DAYS;

        // Grandfathering check (for shares bought before 31-Jan-2018)
        boolean isGrandfathered = buy.getTradeDate().isBefore(GRANDFATHERING_DATE) && isLongTerm;
        BigDecimal grandfatheredCost = null;
        
        if (isGrandfathered) {
            // In real implementation, fetch FMV on 31-Jan-2018 from database
            // For now, assume FMV = cost (simplified)
            grandfatheredCost = totalCost;
            log.info("Grandfathering applied for {}: original cost ₹{}", buy.getTradingSymbol(), totalCost);
        }

        // Calculate capital gain
        BigDecimal effectiveCost = isGrandfathered && grandfatheredCost != null ? 
                grandfatheredCost : totalCost;
        
        BigDecimal gain = totalSaleValue.subtract(effectiveCost);
        BigDecimal capitalGain = gain.max(BigDecimal.ZERO);
        BigDecimal capitalLoss = gain.negate().max(BigDecimal.ZERO);

        // STT
        BigDecimal sttPaid = (buy.getStt() != null ? buy.getStt() : BigDecimal.ZERO)
                .add(sell.getStt() != null ? sell.getStt() : BigDecimal.ZERO)
                .multiply(sellProportion);

        // Tax calculation
        BigDecimal taxRate = isLongTerm ? new BigDecimal("12.5") : new BigDecimal("15");
        BigDecimal taxableGain = capitalGain;
        BigDecimal taxAmount = taxableGain.multiply(taxRate).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        String calculation = generateCalculationExplanation(buy, sell, quantity, totalCost, 
                totalSaleValue, holdingDays, isLongTerm, capitalGain, capitalLoss, taxAmount);

        return CapitalGainCalculation.builder()
                .tradingSymbol(buy.getTradingSymbol())
                .isin(buy.getIsin())
                .buyDate(buy.getTradeDate())
                .buyQuantity(quantity)
                .buyPrice(buy.getPrice())
                .buyAmount(buyAmount)
                .buyCharges(buyCharges)
                .totalCost(totalCost)
                .sellDate(sell.getTradeDate())
                .sellQuantity(quantity)
                .sellPrice(sell.getPrice())
                .sellAmount(sellAmount)
                .sellCharges(sellCharges)
                .totalSaleValue(totalSaleValue)
                .holdingDays(holdingDays)
                .holdingPeriod(formatHoldingPeriod(holdingDays))
                .gainType(isLongTerm ? CapitalGainCalculation.GainType.LONG_TERM : 
                        CapitalGainCalculation.GainType.SHORT_TERM)
                .isGrandfathered(isGrandfathered)
                .grandfatheredCost(grandfatheredCost)
                .capitalGain(capitalGain)
                .capitalLoss(capitalLoss)
                .sttPaid(sttPaid)
                .sttPaidOnPurchase(buy.getStt() != null && buy.getStt().compareTo(BigDecimal.ZERO) > 0)
                .sttPaidOnSale(sell.getStt() != null && sell.getStt().compareTo(BigDecimal.ZERO) > 0)
                .taxableGain(taxableGain)
                .taxRate(taxRate)
                .taxAmount(taxAmount)
                .calculation(calculation)
                .build();
    }

    /**
     * Generate calculation explanation
     */
    private String generateCalculationExplanation(TradeTransaction buy, TradeTransaction sell, 
                                                  int quantity, BigDecimal totalCost,
                                                  BigDecimal totalSaleValue, long holdingDays,
                                                  boolean isLongTerm, BigDecimal capitalGain,
                                                  BigDecimal capitalLoss, BigDecimal taxAmount) {
        StringBuilder sb = new StringBuilder();
        
        sb.append(String.format("Stock: %s | Qty: %d\n", buy.getTradingSymbol(), quantity));
        sb.append(String.format("Buy Date: %s | Sell Date: %s\n", buy.getTradeDate(), sell.getTradeDate()));
        sb.append(String.format("Holding Period: %d days (%s)\n", holdingDays, isLongTerm ? "LTCG" : "STCG"));
        sb.append(String.format("\nPurchase: ₹%s (including charges)\n", formatAmount(totalCost)));
        sb.append(String.format("Sale: ₹%s (after charges)\n", formatAmount(totalSaleValue)));
        
        if (capitalGain.compareTo(BigDecimal.ZERO) > 0) {
            sb.append(String.format("\nCapital Gain: ₹%s\n", formatAmount(capitalGain)));
            sb.append(String.format("Tax Rate: %.1f%%\n", isLongTerm ? 12.5 : 15.0));
            sb.append(String.format("Tax Amount: ₹%s", formatAmount(taxAmount)));
        } else {
            sb.append(String.format("\nCapital Loss: ₹%s (can be carried forward)", formatAmount(capitalLoss)));
        }

        return sb.toString();
    }

    /**
     * Generate Schedule 112A (LTCG on equity)
     */
    public Schedule112A generateSchedule112A(CapitalGainsSummary summary) {
        List<Schedule112A.AssetDetail> assetDetails = summary.getLtcgTransactions().stream()
                .map(cg -> Schedule112A.AssetDetail.builder()
                        .nameOfAsset(cg.getTradingSymbol())
                        .isin(cg.getIsin())
                        .dateOfAcquisition(cg.getBuyDate().toString())
                        .dateOfSale(cg.getSellDate().toString())
                        .saleValue(cg.getTotalSaleValue())
                        .costOfAcquisition(cg.getTotalCost())
                        .isGrandfathered(cg.getIsGrandfathered())
                        .fmvOn31Jan2018(cg.getFmvOn31Jan2018())
                        .capitalGain(cg.getCapitalGain())
                        .build())
                .collect(Collectors.toList());

        BigDecimal fullValue = summary.getLtcgTransactions().stream()
                .map(CapitalGainCalculation::getTotalSaleValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal deductions = summary.getLtcgTransactions().stream()
                .map(CapitalGainCalculation::getSellCharges)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal cost = summary.getLtcgTransactions().stream()
                .map(cg -> cg.getIsGrandfathered() != null && cg.getIsGrandfathered() && 
                        cg.getGrandfatheredCost() != null ? 
                        cg.getGrandfatheredCost() : cg.getTotalCost())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return Schedule112A.builder()
                .assessmentYear(summary.getAssessmentYear())
                .assetDetails(assetDetails)
                .fullValueOfConsideration(fullValue)
                .deductions(deductions)
                .balanceA(fullValue.subtract(deductions))
                .costOfAcquisition(cost)
                .costOfImprovement(BigDecimal.ZERO)
                .costOfAcquisitionIndexed(cost) // No indexation for equity
                .costOfImprovementIndexed(BigDecimal.ZERO)
                .totalCost(cost)
                .longTermCapitalGain(summary.getNetLtcg())
                .deductionU54(BigDecimal.ZERO)
                .deductionU54EC(BigDecimal.ZERO)
                .deductionU54F(BigDecimal.ZERO)
                .totalDeductions(BigDecimal.ZERO)
                .netLongTermCapitalGain(summary.getNetLtcg())
                .exemptionLimit(summary.getLtcgExemptionLimit())
                .exemptionAvailed(summary.getLtcgExemption())
                .taxableGain(summary.getTaxableLtcg())
                .taxRate(summary.getLtcgRate())
                .taxAmount(summary.getLtcgTax())
                .build();
    }

    /**
     * Generate Schedule CG
     */
    public ScheduleCG generateScheduleCG(CapitalGainsSummary summary) {
        List<ScheduleCG.ShortTermGain> stcgList = summary.getStcgTransactions().stream()
                .map(cg -> ScheduleCG.ShortTermGain.builder()
                        .nameOfAsset(cg.getTradingSymbol())
                        .isin(cg.getIsin())
                        .dateOfAcquisition(cg.getBuyDate().toString())
                        .dateOfSale(cg.getSellDate().toString())
                        .saleValue(cg.getTotalSaleValue())
                        .costOfAcquisition(cg.getTotalCost())
                        .expenses(cg.getSellCharges())
                        .stcg(cg.getCapitalGain())
                        .sttPaid(cg.getSttPaidOnSale())
                        .build())
                .collect(Collectors.toList());

        return ScheduleCG.builder()
                .assessmentYear(summary.getAssessmentYear())
                .shortTermGains(stcgList)
                .totalStcg(summary.getNetStcg())
                .stcgTaxRate(summary.getStcgRate())
                .stcgTax(summary.getStcgTax())
                .ltcgFrom112A(summary.getNetLtcg())
                .ltcgTaxFrom112A(summary.getLtcgTax())
                .currentYearStcgLoss(summary.getTotalStcgLosses())
                .currentYearLtcgLoss(summary.getTotalLtcgLosses())
                .broughtForwardStcgLoss(BigDecimal.ZERO)
                .broughtForwardLtcgLoss(BigDecimal.ZERO)
                .lossSetOff(BigDecimal.ZERO)
                .netStcg(summary.getNetStcg())
                .netLtcg(summary.getNetLtcg())
                .totalCapitalGains(summary.getNetCapitalGains())
                .totalCapitalGainsTax(summary.getTotalTax())
                .build();
    }

    private List<String> generateRecommendations(BigDecimal netStcg, BigDecimal netLtcg, BigDecimal taxableLtcg) {
        List<String> recommendations = new ArrayList<>();

        if (netStcg.compareTo(BigDecimal.ZERO) > 0) {
            recommendations.add("💡 STCG is taxed at 15%. Consider holding for 12+ months for LTCG benefits");
        }

        if (taxableLtcg.compareTo(BigDecimal.ZERO) > 0) {
            recommendations.add(String.format(
                    "💡 You used ₹1.25L LTCG exemption. Taxable LTCG: ₹%s at 12.5%%",
                    formatAmount(taxableLtcg)
            ));
        }

        if (netLtcg.compareTo(new BigDecimal("125000")) < 0) {
            BigDecimal remaining = new BigDecimal("125000").subtract(netLtcg);
            recommendations.add(String.format(
                    "💡 You can realize ₹%s more LTCG tax-free (within ₹1.25L limit)",
                    formatAmount(remaining)
            ));
        }

        return recommendations;
    }

    private List<String> generateWarnings(List<CapitalGainCalculation> capitalGains) {
        List<String> warnings = new ArrayList<>();

        long noSttCount = capitalGains.stream()
                .filter(cg -> !cg.getSttPaidOnSale())
                .count();

        if (noSttCount > 0) {
            warnings.add(String.format(
                    "⚠️ %d transactions without STT. Concessional tax rates (15%%/12.5%%) require STT payment",
                    noSttCount
            ));
        }

        return warnings;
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

    private String formatAmount(BigDecimal amount) {
        return String.format("%,d", amount.setScale(0, RoundingMode.HALF_UP).longValue());
    }
}

