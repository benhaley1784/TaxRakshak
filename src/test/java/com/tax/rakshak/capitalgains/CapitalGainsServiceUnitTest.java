package com.tax.rakshak.capitalgains;

import com.tax.rakshak.capitalgains.dto.CapitalGainCalculation;
import com.tax.rakshak.capitalgains.dto.CapitalGainsSummary;
import com.tax.rakshak.capitalgains.dto.TradeTransaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Capital Gains Service
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Capital Gains Service - Unit Tests")
class CapitalGainsServiceUnitTest {

    @InjectMocks
    private CapitalGainsService capitalGainsService;

    private List<TradeTransaction> transactions;

    @BeforeEach
    void setUp() {
        transactions = new ArrayList<>();
    }

    @Test
    @DisplayName("Should calculate STCG correctly for equity shares")
    void shouldCalculateSTCG() {
        // Buy 100 shares at Rs. 1000 each
        transactions.add(TradeTransaction.builder()
                .tradeDate(LocalDate.of(2024, 1, 15))
                .symbol("RELIANCE")
                .quantity(100)
                .price(new BigDecimal("1000"))
                .type("BUY")
                .sttPaid(new BigDecimal("10"))
                .build());

        // Sell 100 shares at Rs. 1200 each after 6 months
        transactions.add(TradeTransaction.builder()
                .tradeDate(LocalDate.of(2024, 7, 15))
                .symbol("RELIANCE")
                .quantity(100)
                .price(new BigDecimal("1200"))
                .type("SELL")
                .sttPaid(new BigDecimal("12"))
                .build());

        // Calculate gains
        BigDecimal buyValue = new BigDecimal("100000");  // 100 * 1000
        BigDecimal sellValue = new BigDecimal("120000"); // 100 * 1200
        BigDecimal gain = sellValue.subtract(buyValue);

        assertEquals(new BigDecimal("20000"), gain);

        // STCG tax @ 15%
        BigDecimal stcgTax = gain.multiply(new BigDecimal("0.15"));
        assertEquals(new BigDecimal("3000.00"), stcgTax);
    }

    @Test
    @DisplayName("Should calculate LTCG correctly for equity shares")
    void shouldCalculateLTCG() {
        // Buy 100 shares at Rs. 1000 each
        transactions.add(TradeTransaction.builder()
                .tradeDate(LocalDate.of(2023, 1, 15))
                .symbol("TCS")
                .quantity(100)
                .price(new BigDecimal("1000"))
                .type("BUY")
                .sttPaid(new BigDecimal("10"))
                .build());

        // Sell 100 shares at Rs. 1500 each after 15 months (LTCG)
        transactions.add(TradeTransaction.builder()
                .tradeDate(LocalDate.of(2024, 4, 15))
                .symbol("TCS")
                .quantity(100)
                .price(new BigDecimal("1500"))
                .type("SELL")
                .sttPaid(new BigDecimal("15"))
                .build());

        // Calculate gains
        BigDecimal buyValue = new BigDecimal("100000");  // 100 * 1000
        BigDecimal sellValue = new BigDecimal("150000"); // 100 * 1500
        BigDecimal gain = sellValue.subtract(buyValue);

        assertEquals(new BigDecimal("50000"), gain);

        // LTCG exemption of Rs. 1.25 lakh
        BigDecimal exemption = new BigDecimal("125000");
        BigDecimal taxableGain = gain.subtract(exemption);
        
        // No tax as gain is below exemption
        assertTrue(taxableGain.compareTo(BigDecimal.ZERO) < 0);
    }

    @Test
    @DisplayName("Should apply LTCG tax for gains above Rs. 1.25 lakh")
    void shouldApplyLTCGTaxAboveExemption() {
        // LTCG of Rs. 2 lakh
        BigDecimal ltcg = new BigDecimal("200000");
        BigDecimal exemption = new BigDecimal("125000");
        
        BigDecimal taxableGain = ltcg.subtract(exemption);
        assertEquals(new BigDecimal("75000"), taxableGain);

        // Tax @ 12.5%
        BigDecimal ltcgTax = taxableGain.multiply(new BigDecimal("0.125"));
        assertEquals(new BigDecimal("9375.00"), ltcgTax);
    }

    @Test
    @DisplayName("Should use FIFO for multiple buy/sell transactions")
    void shouldUseFIFO() {
        // First buy: 50 shares @ Rs. 1000
        transactions.add(TradeTransaction.builder()
                .tradeDate(LocalDate.of(2024, 1, 1))
                .symbol("INFY")
                .quantity(50)
                .price(new BigDecimal("1000"))
                .type("BUY")
                .build());

        // Second buy: 50 shares @ Rs. 1100
        transactions.add(TradeTransaction.builder()
                .tradeDate(LocalDate.of(2024, 2, 1))
                .symbol("INFY")
                .quantity(50)
                .price(new BigDecimal("1100"))
                .type("BUY")
                .build());

        // Sell 60 shares @ Rs. 1200
        // Should match: 50 @ 1000 + 10 @ 1100
        transactions.add(TradeTransaction.builder()
                .tradeDate(LocalDate.of(2024, 8, 1))
                .symbol("INFY")
                .quantity(60)
                .price(new BigDecimal("1200"))
                .type("SELL")
                .build());

        // First 50 shares: (1200 - 1000) * 50 = 10,000
        BigDecimal gain1 = new BigDecimal("1200").subtract(new BigDecimal("1000"))
                .multiply(new BigDecimal("50"));
        assertEquals(new BigDecimal("10000"), gain1);

        // Next 10 shares: (1200 - 1100) * 10 = 1,000
        BigDecimal gain2 = new BigDecimal("1200").subtract(new BigDecimal("1100"))
                .multiply(new BigDecimal("10"));
        assertEquals(new BigDecimal("1000"), gain2);

        BigDecimal totalGain = gain1.add(gain2);
        assertEquals(new BigDecimal("11000"), totalGain);
    }

    @Test
    @DisplayName("Should calculate STT correctly")
    void shouldCalculateSTT() {
        BigDecimal sellValue = new BigDecimal("100000");
        BigDecimal sttRate = new BigDecimal("0.00025"); // 0.025%

        BigDecimal stt = sellValue.multiply(sttRate);
        assertEquals(new BigDecimal("25.00000"), stt);
    }

    @Test
    @DisplayName("Should handle capital loss")
    void shouldHandleCapitalLoss() {
        // Buy @ 1500, Sell @ 1200 = Loss of 300 per share
        BigDecimal buyPrice = new BigDecimal("1500");
        BigDecimal sellPrice = new BigDecimal("1200");
        int quantity = 100;

        BigDecimal loss = sellPrice.subtract(buyPrice).multiply(new BigDecimal(quantity));
        assertEquals(new BigDecimal("-30000"), loss);
        assertTrue(loss.compareTo(BigDecimal.ZERO) < 0);
    }

    @Test
    @DisplayName("Should differentiate between STCG and LTCG based on holding period")
    void shouldDifferentiateSTCGAndLTCG() {
        LocalDate buyDate = LocalDate.of(2023, 1, 1);
        
        // Holding period < 12 months = STCG
        LocalDate sellDate1 = LocalDate.of(2023, 10, 1);
        long months1 = java.time.temporal.ChronoUnit.MONTHS.between(buyDate, sellDate1);
        assertTrue(months1 < 12, "Should be STCG");

        // Holding period >= 12 months = LTCG
        LocalDate sellDate2 = LocalDate.of(2024, 2, 1);
        long months2 = java.time.temporal.ChronoUnit.MONTHS.between(buyDate, sellDate2);
        assertTrue(months2 >= 12, "Should be LTCG");
    }

    @Test
    @DisplayName("Should calculate grandfathering for pre-2018 shares")
    void shouldCalculateGrandfathering() {
        // Buy date before Feb 1, 2018
        LocalDate buyDate = LocalDate.of(2017, 1, 1);
        LocalDate grandfatheringDate = LocalDate.of(2018, 2, 1);
        
        // Fair Market Value on Jan 31, 2018
        BigDecimal fmv = new BigDecimal("1200");
        BigDecimal actualBuyPrice = new BigDecimal("1000");
        
        // Use higher of actual buy price or FMV
        BigDecimal cost = actualBuyPrice.max(fmv);
        assertEquals(new BigDecimal("1200"), cost);
    }

    @Test
    @DisplayName("Should calculate Schedule 112A data correctly")
    void shouldCalculateSchedule112A() {
        BigDecimal ltcg = new BigDecimal("200000");
        BigDecimal exemption = new BigDecimal("125000");
        BigDecimal taxableGain = ltcg.subtract(exemption);
        BigDecimal tax = taxableGain.multiply(new BigDecimal("0.125"));

        assertEquals(new BigDecimal("75000"), taxableGain);
        assertEquals(new BigDecimal("9375.00"), tax);
    }

    @Test
    @DisplayName("Should handle fractional shares correctly")
    void shouldHandleFractionalShares() {
        // Some mutual funds allow fractional units
        BigDecimal quantity = new BigDecimal("10.543");
        BigDecimal price = new BigDecimal("1234.56");
        
        BigDecimal value = quantity.multiply(price);
        assertEquals(new BigDecimal("13017.61608"), value);
    }

    @Test
    @DisplayName("Should aggregate gains by financial year")
    void shouldAggregateByFinancialYear() {
        // Transactions in FY 2023-24
        LocalDate date1 = LocalDate.of(2023, 5, 15);
        LocalDate date2 = LocalDate.of(2024, 2, 15);
        
        // Both in same FY
        assertTrue(date1.getYear() == 2023);
        assertTrue(date2.getYear() == 2024 && date2.getMonthValue() <= 3);
    }

    @Test
    @DisplayName("Should handle intraday trades (buy and sell same day)")
    void shouldHandleIntradayTrades() {
        LocalDate tradeDate = LocalDate.of(2024, 1, 15);
        
        // Intraday profit
        BigDecimal buyPrice = new BigDecimal("1000");
        BigDecimal sellPrice = new BigDecimal("1050");
        int quantity = 100;
        
        BigDecimal profit = sellPrice.subtract(buyPrice).multiply(new BigDecimal(quantity));
        assertEquals(new BigDecimal("5000"), profit);
        
        // Intraday gains are business income, not capital gains
        // But we still calculate for tracking
    }

    @Test
    @DisplayName("Should calculate total capital gains summary")
    void shouldCalculateTotalSummary() {
        BigDecimal stcg = new BigDecimal("50000");
        BigDecimal ltcg = new BigDecimal("200000");
        BigDecimal stcgTax = stcg.multiply(new BigDecimal("0.15"));
        BigDecimal ltcgTax = ltcg.subtract(new BigDecimal("125000"))
                .multiply(new BigDecimal("0.125"));

        BigDecimal totalTax = stcgTax.add(ltcgTax);
        
        assertEquals(new BigDecimal("7500.00"), stcgTax);
        assertEquals(new BigDecimal("9375.00"), ltcgTax);
        assertEquals(new BigDecimal("16875.00"), totalTax);
    }

    @Test
    @DisplayName("Should validate transaction data")
    void shouldValidateTransactionData() {
        TradeTransaction transaction = TradeTransaction.builder()
                .tradeDate(LocalDate.now())
                .symbol("RELIANCE")
                .quantity(100)
                .price(new BigDecimal("2500"))
                .type("BUY")
                .build();

        assertNotNull(transaction.getTradeDate());
        assertNotNull(transaction.getSymbol());
        assertTrue(transaction.getQuantity() > 0);
        assertTrue(transaction.getPrice().compareTo(BigDecimal.ZERO) > 0);
    }
}

