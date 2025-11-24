package com.tax.rakshak.crypto.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Virtual Digital Asset (Cryptocurrency) Transaction
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VDATransaction {

    private String cryptocurrency;      // BTC, ETH, USDT, etc.
    private String exchange;           // WazirX, Binance, etc.
    
    private TransactionType transactionType;
    private LocalDateTime transactionDate;
    
    private BigDecimal quantity;       // Amount of crypto
    private BigDecimal price;          // Price per unit in INR
    private BigDecimal amount;         // Total amount in INR
    
    // Fees and charges
    private BigDecimal tradingFee;
    private BigDecimal gst;
    private BigDecimal totalFees;
    
    // TDS (1% on transfer - Section 194S)
    private BigDecimal tdsDeducted;
    
    // Net amount
    private BigDecimal netAmount;
    
    // Transaction ID
    private String transactionId;
    
    public enum TransactionType {
        BUY("Buy"),
        SELL("Sell"),
        DEPOSIT("Deposit"),
        WITHDRAWAL("Withdrawal"),
        REWARD("Reward/Staking"),
        AIRDROP("Airdrop"),
        GIFT("Gift Received");

        private final String description;

        TransactionType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Is this a taxable event?
     */
    public boolean isTaxableEvent() {
        return transactionType == TransactionType.SELL;
    }

    /**
     * Is this an acquisition?
     */
    public boolean isAcquisition() {
        return transactionType == TransactionType.BUY ||
               transactionType == TransactionType.REWARD ||
               transactionType == TransactionType.AIRDROP ||
               transactionType == TransactionType.GIFT;
    }
}

