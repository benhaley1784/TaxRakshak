package com.tax.rakshak.crypto;

import com.tax.rakshak.crypto.dto.VDATransaction;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Parser for cryptocurrency exchange CSVs
 * Supports: WazirX, Binance
 */
@Slf4j
@Service
public class CryptoExchangeParser {

    private static final DateTimeFormatter[] DATE_FORMATS = {
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    };

    /**
     * Parse exchange CSV file
     */
    public List<VDATransaction> parseStatement(MultipartFile file, String exchange) throws Exception {
        log.info("Parsing {} crypto statement", exchange);

        List<VDATransaction> transactions = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT.withFirstRecordAsHeader());

            switch (exchange.toUpperCase()) {
                case "WAZIRX":
                    transactions = parseWazirXStatement(csvParser);
                    break;
                case "BINANCE":
                    transactions = parseBinanceStatement(csvParser);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported exchange: " + exchange);
            }
        }

        log.info("Parsed {} VDA transactions from {} statement", transactions.size(), exchange);
        return transactions;
    }

    /**
     * Parse WazirX statement
     * Expected columns: Date, Pair, Type, Quantity, Price, Fee, Total, etc.
     */
    private List<VDATransaction> parseWazirXStatement(CSVParser csvParser) {
        List<VDATransaction> transactions = new ArrayList<>();

        for (CSVRecord record : csvParser) {
            try {
                String pair = record.get("Pair").toUpperCase();
                String[] parts = pair.split("/");
                String crypto = parts.length > 0 ? parts[0] : pair;

                VDATransaction transaction = VDATransaction.builder()
                        .cryptocurrency(crypto)
                        .exchange("WazirX")
                        .transactionType(parseTransactionType(record.get("Type")))
                        .transactionDate(parseDateTime(record.get("Date")))
                        .quantity(parseBigDecimal(record.get("Quantity")))
                        .price(parseBigDecimal(record.get("Price")))
                        .amount(parseBigDecimal(record.get("Total")))
                        .tradingFee(parseBigDecimal(record.get("Fee")))
                        .tdsDeducted(parseBigDecimal(record.get("TDS")))
                        .transactionId(record.get("Order ID"))
                        .build();

                // Calculate totals
                transaction.setTotalFees(transaction.getTradingFee() != null ? 
                        transaction.getTradingFee() : BigDecimal.ZERO);
                
                if (transaction.getTransactionType() == VDATransaction.TransactionType.BUY) {
                    transaction.setNetAmount(transaction.getAmount().add(transaction.getTotalFees()));
                } else {
                    transaction.setNetAmount(transaction.getAmount().subtract(transaction.getTotalFees())
                            .subtract(transaction.getTdsDeducted() != null ? 
                                    transaction.getTdsDeducted() : BigDecimal.ZERO));
                }

                transactions.add(transaction);
            } catch (Exception e) {
                log.error("Error parsing WazirX record: {}", e.getMessage());
            }
        }

        return transactions;
    }

    /**
     * Parse Binance statement
     * Expected columns: Date(UTC), Coin, Operation, Change, Remark, etc.
     */
    private List<VDATransaction> parseBinanceStatement(CSVParser csvParser) {
        List<VDATransaction> transactions = new ArrayList<>();

        for (CSVRecord record : csvParser) {
            try {
                String operation = record.get("Operation");
                
                // Skip non-trading operations
                if (operation.contains("Deposit") || operation.contains("Withdraw")) {
                    continue;
                }

                VDATransaction transaction = VDATransaction.builder()
                        .cryptocurrency(record.get("Coin"))
                        .exchange("Binance")
                        .transactionType(parseTransactionType(operation))
                        .transactionDate(parseDateTime(record.get("Date(UTC)")))
                        .quantity(parseBigDecimal(record.get("Change")).abs())
                        .amount(parseBigDecimal(record.get("Amount")))
                        .transactionId(record.get("Transaction ID"))
                        .build();

                // Binance might not have direct INR values in all exports
                // You may need to fetch historical prices
                if (transaction.getAmount() != null && transaction.getQuantity() != null) {
                    transaction.setPrice(transaction.getAmount().divide(transaction.getQuantity(), 
                            2, java.math.RoundingMode.HALF_UP));
                }

                transaction.setNetAmount(transaction.getAmount());
                transactions.add(transaction);
            } catch (Exception e) {
                log.error("Error parsing Binance record: {}", e.getMessage());
            }
        }

        return transactions;
    }

    /**
     * Parse transaction type
     */
    private VDATransaction.TransactionType parseTransactionType(String value) {
        if (value == null || value.isEmpty()) return null;

        value = value.toUpperCase();
        
        if (value.contains("BUY")) {
            return VDATransaction.TransactionType.BUY;
        } else if (value.contains("SELL")) {
            return VDATransaction.TransactionType.SELL;
        } else if (value.contains("REWARD") || value.contains("STAKING")) {
            return VDATransaction.TransactionType.REWARD;
        } else if (value.contains("AIRDROP")) {
            return VDATransaction.TransactionType.AIRDROP;
        } else if (value.contains("DEPOSIT")) {
            return VDATransaction.TransactionType.DEPOSIT;
        } else if (value.contains("WITHDRAWAL") || value.contains("WITHDRAW")) {
            return VDATransaction.TransactionType.WITHDRAWAL;
        }

        return null;
    }

    /**
     * Parse date time
     */
    private LocalDateTime parseDateTime(String value) {
        if (value == null || value.isEmpty()) return null;

        for (DateTimeFormatter formatter : DATE_FORMATS) {
            try {
                return LocalDateTime.parse(value, formatter);
            } catch (Exception e) {
                // Try next format
            }
        }

        log.warn("Could not parse datetime: {}", value);
        return null;
    }

    /**
     * Parse BigDecimal
     */
    private BigDecimal parseBigDecimal(String value) {
        if (value == null || value.isEmpty()) return BigDecimal.ZERO;

        try {
            // Remove currency symbols and commas
            value = value.replaceAll("[,₹$]", "").trim();
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            log.warn("Could not parse number: {}", value);
            return BigDecimal.ZERO;
        }
    }
}

