package com.tax.rakshak.crypto;

import com.tax.rakshak.crypto.dto.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for calculating VDA (Crypto) gains and tax
 * 
 * Key rules (Section 115BBH):
 * - 30% flat tax on gains
 * - NO deduction except cost of acquisition
 * - NO loss set-off (losses cannot reduce gains)
 * - 1% TDS on transfer (Section 194S)
 */
@Slf4j
@Service
public class CryptoVDAService {

    private static final BigDecimal VDA_TAX_RATE = new BigDecimal("30");
    private static final BigDecimal TDS_RATE = new BigDecimal("1");

    /**
     * Calculate VDA gains and tax
     */
    public VDASummary calculateVDAGains(List<VDATransaction> transactions, String financialYear) {
        log.info("Calculating VDA gains for {} transactions", transactions.size());

        // Separate buy and sell transactions
        List<VDATransaction> buyTransactions = transactions.stream()
                .filter(VDATransaction::isAcquisition)
                .sorted(Comparator.comparing(VDATransaction::getTransactionDate))
                .collect(Collectors.toList());

        List<VDATransaction> sellTransactions = transactions.stream()
                .filter(VDATransaction::isTaxableEvent)
                .sorted(Comparator.comparing(VDATransaction::getTransactionDate))
                .collect(Collectors.toList());

        // Match sell with buy using FIFO
        List<VDAGainCalculation> gains = matchTransactionsFIFO(buyTransactions, sellTransactions);

        // Separate gains and losses
        List<VDAGainCalculation> profitableTransactions = gains.stream()
                .filter(VDAGainCalculation::isGain)
                .collect(Collectors.toList());

        List<VDAGainCalculation> lossTransactions = gains.stream()
                .filter(VDAGainCalculation::isLoss)
                .collect(Collectors.toList());

        // Calculate totals
        BigDecimal totalGains = profitableTransactions.stream()
                .map(VDAGainCalculation::getGain)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalLosses = lossTransactions.stream()
                .map(VDAGainCalculation::getLoss)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // CRITICAL: Losses CANNOT be set off against gains (Section 115BBH)
        BigDecimal taxableGains = totalGains; // NOT reduced by losses
        BigDecimal nonDeductibleLosses = totalLosses;

        // Calculate tax (30% flat)
        BigDecimal taxOnGains = taxableGains.multiply(VDA_TAX_RATE)
                .divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP);

        // TDS summary
        BigDecimal totalTdsDeducted = transactions.stream()
                .map(t -> t.getTdsDeducted() != null ? t.getTdsDeducted() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Net tax payable (after TDS credit)
        BigDecimal netTaxPayable = taxOnGains.subtract(totalTdsDeducted).max(BigDecimal.ZERO);

        // Turnover
        BigDecimal totalTurnover = sellTransactions.stream()
                .map(t -> t.getAmount() != null ? t.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Crypto-wise summary
        List<VDASummary.CryptoWiseSummary> cryptoWiseSummaries = generateCryptoWiseSummary(gains);

        // Warnings and recommendations
        List<String> warnings = generateWarnings(totalLosses, totalGains);
        List<String> recommendations = generateRecommendations(totalGains, totalLosses, totalTdsDeducted);

        String assessmentYear = getAssessmentYear(financialYear);

        return VDASummary.builder()
                .financialYear(financialYear)
                .assessmentYear(assessmentYear)
                .totalBuyTransactions(buyTransactions.size())
                .totalSellTransactions(sellTransactions.size())
                .totalTurnover(totalTurnover)
                .allTransactions(gains)
                .profitableTransactions(profitableTransactions)
                .lossTransactions(lossTransactions)
                .totalGains(totalGains)
                .totalLosses(totalLosses)
                .taxableGains(taxableGains)
                .nonDeductibleLosses(nonDeductibleLosses)
                .taxRate(VDA_TAX_RATE)
                .taxOnGains(taxOnGains)
                .totalTdsDeducted(totalTdsDeducted)
                .grossTaxLiability(taxOnGains)
                .netTaxPayable(netTaxPayable)
                .cryptoWiseSummaries(cryptoWiseSummaries)
                .warnings(warnings)
                .recommendations(recommendations)
                .build();
    }

    /**
     * Match sell transactions with buy transactions using FIFO
     */
    private List<VDAGainCalculation> matchTransactionsFIFO(List<VDATransaction> buyTransactions,
                                                            List<VDATransaction> sellTransactions) {
        List<VDAGainCalculation> gains = new ArrayList<>();

        // Group by cryptocurrency
        Map<String, Queue<VDATransaction>> buyQueue = new HashMap<>();
        for (VDATransaction buy : buyTransactions) {
            buyQueue.computeIfAbsent(buy.getCryptocurrency(), k -> new LinkedList<>()).add(buy);
        }

        // Match sells with buys (FIFO)
        for (VDATransaction sell : sellTransactions) {
            Queue<VDATransaction> buys = buyQueue.get(sell.getCryptocurrency());
            if (buys == null || buys.isEmpty()) {
                log.warn("No matching buy for sell: {}", sell.getCryptocurrency());
                continue;
            }

            BigDecimal remainingQty = sell.getQuantity();

            while (remainingQty.compareTo(BigDecimal.ZERO) > 0 && !buys.isEmpty()) {
                VDATransaction buy = buys.peek();
                
                BigDecimal qtyToMatch = remainingQty.min(buy.getQuantity());

                VDAGainCalculation gain = calculateGain(buy, sell, qtyToMatch);
                gains.add(gain);

                remainingQty = remainingQty.subtract(qtyToMatch);
                
                // Update buy quantity
                buy.setQuantity(buy.getQuantity().subtract(qtyToMatch));
                if (buy.getQuantity().compareTo(BigDecimal.ZERO) == 0) {
                    buys.poll(); // Remove fully matched buy
                }
            }
        }

        return gains;
    }

    /**
     * Calculate gain for a matched transaction
     */
    private VDAGainCalculation calculateGain(VDATransaction buy, VDATransaction sell, BigDecimal quantity) {
        // Calculate proportional amounts
        BigDecimal buyProportion = quantity.divide(buy.getQuantity(), 10, RoundingMode.HALF_UP);
        BigDecimal sellProportion = quantity.divide(sell.getQuantity(), 10, RoundingMode.HALF_UP);

        BigDecimal buyAmount = buy.getAmount().multiply(buyProportion);
        BigDecimal buyFees = (buy.getTotalFees() != null ? buy.getTotalFees() : BigDecimal.ZERO).multiply(buyProportion);
        BigDecimal totalCost = buyAmount.add(buyFees);

        BigDecimal sellAmount = sell.getAmount().multiply(sellProportion);
        BigDecimal sellFees = (sell.getTotalFees() != null ? sell.getTotalFees() : BigDecimal.ZERO).multiply(sellProportion);
        BigDecimal totalSaleValue = sellAmount.subtract(sellFees);

        // TDS
        BigDecimal tdsDeducted = (sell.getTdsDeducted() != null ? sell.getTdsDeducted() : BigDecimal.ZERO)
                .multiply(sellProportion);

        // Calculate gain/loss
        BigDecimal netProceeds = totalSaleValue.subtract(tdsDeducted);
        BigDecimal profitOrLoss = netProceeds.subtract(totalCost);
        
        BigDecimal gain = profitOrLoss.max(BigDecimal.ZERO);
        BigDecimal loss = profitOrLoss.negate().max(BigDecimal.ZERO);

        // Tax calculation (only on gains)
        BigDecimal taxableGain = gain;
        BigDecimal taxAmount = taxableGain.multiply(VDA_TAX_RATE)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        // Loss note
        String lossNote = loss.compareTo(BigDecimal.ZERO) > 0 ?
                "⚠️ This loss CANNOT be set off against other VDA gains or any other income (Section 115BBH)" : null;

        String calculation = generateCalculationExplanation(buy, sell, quantity, totalCost, 
                totalSaleValue, tdsDeducted, gain, loss);

        return VDAGainCalculation.builder()
                .cryptocurrency(buy.getCryptocurrency())
                .buyDate(buy.getTransactionDate())
                .buyQuantity(quantity)
                .buyPrice(buy.getPrice())
                .buyAmount(buyAmount)
                .buyFees(buyFees)
                .totalCost(totalCost)
                .sellDate(sell.getTransactionDate())
                .sellQuantity(quantity)
                .sellPrice(sell.getPrice())
                .sellAmount(sellAmount)
                .sellFees(sellFees)
                .totalSaleValue(totalSaleValue)
                .tdsDeducted(tdsDeducted)
                .gain(gain)
                .loss(loss)
                .taxRate(VDA_TAX_RATE)
                .taxableGain(taxableGain)
                .taxAmount(taxAmount)
                .lossNote(lossNote)
                .calculation(calculation)
                .build();
    }

    /**
     * Generate VDA Schedule for ITR
     */
    public VDASchedule generateVDASchedule(VDASummary summary) {
        List<VDASchedule.VDATransactionDetail> transactionDetails = summary.getAllTransactions().stream()
                .map(vda -> VDASchedule.VDATransactionDetail.builder()
                        .nameOfVDA(vda.getCryptocurrency())
                        .dateOfAcquisition(vda.getBuyDate().toString())
                        .dateOfTransfer(vda.getSellDate().toString())
                        .saleConsideration(vda.getTotalSaleValue())
                        .costOfAcquisition(vda.getTotalCost())
                        .gainOrLoss(vda.isGain() ? vda.getGain() : vda.getLoss().negate())
                        .isGain(vda.isGain())
                        .remarks(vda.getLossNote())
                        .build())
                .collect(Collectors.toList());

        BigDecimal totalSale = summary.getAllTransactions().stream()
                .map(VDAGainCalculation::getTotalSaleValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCost = summary.getAllTransactions().stream()
                .map(VDAGainCalculation::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<String> importantNotes = Arrays.asList(
                "⚠️ Income from VDA is taxed at flat 30% under Section 115BBH",
                "⚠️ No deduction (except cost of acquisition) is allowed",
                "⚠️ Losses from VDA CANNOT be set off against any other income",
                "⚠️ VDA losses cannot even be set off against other VDA gains",
                "⚠️ 1% TDS is deductible u/s 194S on transfer of VDA",
                "💡 Keep all transaction records and exchange statements for 7 years"
        );

        return VDASchedule.builder()
                .assessmentYear(summary.getAssessmentYear())
                .transactionDetails(transactionDetails)
                .totalSaleConsideration(totalSale)
                .totalCostOfAcquisition(totalCost)
                .totalGains(summary.getTotalGains())
                .totalLosses(summary.getTotalLosses())
                .taxableIncome(summary.getTaxableGains())
                .nonDeductibleLosses(summary.getNonDeductibleLosses())
                .tdsByExchange(summary.getTotalTdsDeducted())
                .tdsDetails(new ArrayList<>()) // User needs to add from Form 26AS
                .taxRate(VDA_TAX_RATE)
                .taxBeforeTDS(summary.getGrossTaxLiability())
                .tdsCredit(summary.getTotalTdsDeducted())
                .netTaxPayable(summary.getNetTaxPayable())
                .importantNotes(importantNotes)
                .build();
    }

    /**
     * Generate crypto-wise summary
     */
    private List<VDASummary.CryptoWiseSummary> generateCryptoWiseSummary(List<VDAGainCalculation> gains) {
        Map<String, List<VDAGainCalculation>> byCrypto = gains.stream()
                .collect(Collectors.groupingBy(VDAGainCalculation::getCryptocurrency));

        return byCrypto.entrySet().stream()
                .map(entry -> {
                    String crypto = entry.getKey();
                    List<VDAGainCalculation> cryptoGains = entry.getValue();

                    BigDecimal totalGains = cryptoGains.stream()
                            .filter(VDAGainCalculation::isGain)
                            .map(VDAGainCalculation::getGain)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    BigDecimal totalLosses = cryptoGains.stream()
                            .filter(VDAGainCalculation::isLoss)
                            .map(VDAGainCalculation::getLoss)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    BigDecimal tax = totalGains.multiply(VDA_TAX_RATE)
                            .divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP);

                    return VDASummary.CryptoWiseSummary.builder()
                            .cryptocurrency(crypto)
                            .transactions(cryptoGains.size())
                            .totalGains(totalGains)
                            .totalLosses(totalLosses)
                            .taxableGains(totalGains) // Losses NOT deductible
                            .tax(tax)
                            .build();
                })
                .collect(Collectors.toList());
    }

    /**
     * Generate warnings
     */
    private List<String> generateWarnings(BigDecimal totalLosses, BigDecimal totalGains) {
        List<String> warnings = new ArrayList<>();

        if (totalLosses.compareTo(BigDecimal.ZERO) > 0) {
            warnings.add(String.format(
                    "🚨 CRITICAL: You have ₹%s in VDA losses. These losses CANNOT be set off against ₹%s gains or any other income",
                    formatAmount(totalLosses), formatAmount(totalGains)
            ));
            warnings.add("🚨 VDA losses cannot be carried forward to future years either");
        }

        if (totalGains.compareTo(new BigDecimal("1000000")) > 0) {
            warnings.add("⚠️ High VDA gains. Ensure you have maintained complete transaction records");
        }

        return warnings;
    }

    /**
     * Generate recommendations
     */
    private List<String> generateRecommendations(BigDecimal totalGains, BigDecimal totalLosses, BigDecimal tds) {
        List<String> recommendations = new ArrayList<>();

        if (totalGains.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal tax = totalGains.multiply(VDA_TAX_RATE).divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP);
            recommendations.add(String.format(
                    "💡 Your VDA tax liability: ₹%s (30%% of ₹%s gains)",
                    formatAmount(tax), formatAmount(totalGains)
            ));
        }

        if (tds.compareTo(BigDecimal.ZERO) > 0) {
            recommendations.add(String.format(
                    "💡 Claim TDS credit of ₹%s in your ITR (verify from Form 26AS)",
                    formatAmount(tds)
            ));
        }

        if (totalLosses.compareTo(BigDecimal.ZERO) > 0) {
            recommendations.add("💡 Consider holding VDA for longer before booking losses, as they cannot be utilized");
            recommendations.add("💡 Document all loss-making transactions thoroughly for tax records");
        }

        recommendations.add("💡 Maintain complete transaction history from all exchanges for 7 years");

        return recommendations;
    }

    /**
     * Generate calculation explanation
     */
    private String generateCalculationExplanation(VDATransaction buy, VDATransaction sell, 
                                                  BigDecimal quantity, BigDecimal totalCost,
                                                  BigDecimal totalSaleValue, BigDecimal tdsDeducted,
                                                  BigDecimal gain, BigDecimal loss) {
        StringBuilder sb = new StringBuilder();
        
        sb.append(String.format("Crypto: %s | Quantity: %s\n", buy.getCryptocurrency(), quantity));
        sb.append(String.format("Buy Date: %s | Sell Date: %s\n", 
                buy.getTransactionDate().toLocalDate(), sell.getTransactionDate().toLocalDate()));
        sb.append(String.format("\nPurchase Cost: ₹%s (including fees)\n", formatAmount(totalCost)));
        sb.append(String.format("Sale Proceeds: ₹%s (after fees)\n", formatAmount(totalSaleValue)));
        sb.append(String.format("TDS Deducted (1%%): ₹%s\n", formatAmount(tdsDeducted)));
        
        if (gain.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal tax = gain.multiply(VDA_TAX_RATE).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            sb.append(String.format("\n✅ Gain: ₹%s\n", formatAmount(gain)));
            sb.append(String.format("Tax @ 30%%: ₹%s\n", formatAmount(tax)));
        } else {
            sb.append(String.format("\n❌ Loss: ₹%s\n", formatAmount(loss)));
            sb.append("⚠️ This loss CANNOT be set off (Section 115BBH)");
        }

        return sb.toString();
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

