package com.tax.rakshak.capitalgains.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Individual trade transaction
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradeTransaction {

    private String tradingSymbol;
    private String isin;
    private String exchange;
    
    private TransactionType transactionType;
    private LocalDate tradeDate;
    private LocalDate settlementDate;
    
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal amount;
    
    // Charges
    private BigDecimal brokerage;
    private BigDecimal stt;
    private BigDecimal exchangeTurnover;
    private BigDecimal sebiTurnover;
    private BigDecimal gst;
    private BigDecimal stampDuty;
    private BigDecimal totalCharges;
    
    // Net amount
    private BigDecimal netAmount;
    
    // Asset type
    private AssetType assetType;
    
    // Broker
    private String broker;

    public enum TransactionType {
        BUY,
        SELL
    }

    public enum AssetType {
        EQUITY("Equity/Shares"),
        MUTUAL_FUND("Mutual Funds"),
        DEBT("Bonds/Debentures"),
        UNLISTED("Unlisted Securities"),
        CRYPTO("Virtual Digital Assets");

        private final String description;

        AssetType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}

