package com.tax.rakshak.capitalgains;

import com.tax.rakshak.capitalgains.dto.TradeTransaction;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Parser for broker statements (Zerodha, Groww, Upstox)
 */
@Slf4j
@Service
public class BrokerStatementParser {

    private static final DateTimeFormatter[] DATE_FORMATS = {
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("dd-MMM-yyyy")
    };

    /**
     * Parse broker statement Excel file
     */
    public List<TradeTransaction> parseStatement(MultipartFile file, String broker) throws IOException {
        log.info("Parsing {} statement", broker);

        Workbook workbook = WorkbookFactory.create(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);

        List<TradeTransaction> transactions = new ArrayList<>();

        switch (broker.toUpperCase()) {
            case "ZERODHA":
                transactions = parseZerodhaStatement(sheet);
                break;
            case "GROWW":
                transactions = parseGrowwStatement(sheet);
                break;
            case "UPSTOX":
                transactions = parseUpstoxStatement(sheet);
                break;
            default:
                throw new IllegalArgumentException("Unsupported broker: " + broker);
        }

        workbook.close();

        log.info("Parsed {} transactions from {} statement", transactions.size(), broker);
        return transactions;
    }

    /**
     * Parse Zerodha statement
     * Expected columns: Trade Date, Settlement Date, Symbol, ISIN, Buy/Sell, Quantity, Price, Amount, Brokerage, STT, etc.
     */
    private List<TradeTransaction> parseZerodhaStatement(Sheet sheet) {
        List<TradeTransaction> transactions = new ArrayList<>();

        // Find header row
        int headerRowIndex = findHeaderRow(sheet, "symbol", "trade");
        if (headerRowIndex == -1) {
            headerRowIndex = 0; // Default to first row
        }

        Row headerRow = sheet.getRow(headerRowIndex);
        if (headerRow == null) {
            log.warn("No header row found");
            return transactions;
        }

        // Map column names to indices
        java.util.Map<String, Integer> columnMap = mapColumns(headerRow);

        // Parse data rows
        for (int i = headerRowIndex + 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null || isRowEmpty(row)) {
                continue;
            }

            try {
                TradeTransaction transaction = TradeTransaction.builder()
                        .tradingSymbol(getCellValue(row, columnMap.get("symbol")))
                        .isin(getCellValue(row, columnMap.get("isin")))
                        .exchange(getCellValue(row, columnMap.get("exchange")))
                        .transactionType(parseTransactionType(getCellValue(row, columnMap.get("type"))))
                        .tradeDate(parseDate(getCellValue(row, columnMap.get("trade_date"))))
                        .settlementDate(parseDate(getCellValue(row, columnMap.get("settlement_date"))))
                        .quantity(parseInteger(getCellValue(row, columnMap.get("quantity"))))
                        .price(parseBigDecimal(getCellValue(row, columnMap.get("price"))))
                        .amount(parseBigDecimal(getCellValue(row, columnMap.get("amount"))))
                        .brokerage(parseBigDecimal(getCellValue(row, columnMap.get("brokerage"))))
                        .stt(parseBigDecimal(getCellValue(row, columnMap.get("stt"))))
                        .exchangeTurnover(parseBigDecimal(getCellValue(row, columnMap.get("turnover"))))
                        .gst(parseBigDecimal(getCellValue(row, columnMap.get("gst"))))
                        .stampDuty(parseBigDecimal(getCellValue(row, columnMap.get("stamp_duty"))))
                        .netAmount(parseBigDecimal(getCellValue(row, columnMap.get("net_amount"))))
                        .assetType(TradeTransaction.AssetType.EQUITY)
                        .broker("Zerodha")
                        .build();

                // Calculate total charges
                transaction.setTotalCharges(calculateTotalCharges(transaction));

                transactions.add(transaction);
            } catch (Exception e) {
                log.error("Error parsing Zerodha row {}: {}", i, e.getMessage());
            }
        }

        return transactions;
    }

    /**
     * Parse Groww statement
     */
    private List<TradeTransaction> parseGrowwStatement(Sheet sheet) {
        List<TradeTransaction> transactions = new ArrayList<>();

        int headerRowIndex = findHeaderRow(sheet, "stock", "date");
        if (headerRowIndex == -1) headerRowIndex = 0;

        Row headerRow = sheet.getRow(headerRowIndex);
        if (headerRow == null) return transactions;

        java.util.Map<String, Integer> columnMap = mapColumns(headerRow);

        for (int i = headerRowIndex + 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null || isRowEmpty(row)) continue;

            try {
                TradeTransaction transaction = TradeTransaction.builder()
                        .tradingSymbol(getCellValue(row, columnMap.get("stock_name")))
                        .isin(getCellValue(row, columnMap.get("isin")))
                        .transactionType(parseTransactionType(getCellValue(row, columnMap.get("action"))))
                        .tradeDate(parseDate(getCellValue(row, columnMap.get("date"))))
                        .quantity(parseInteger(getCellValue(row, columnMap.get("quantity"))))
                        .price(parseBigDecimal(getCellValue(row, columnMap.get("avg_price"))))
                        .amount(parseBigDecimal(getCellValue(row, columnMap.get("total"))))
                        .stt(parseBigDecimal(getCellValue(row, columnMap.get("stt"))))
                        .assetType(TradeTransaction.AssetType.EQUITY)
                        .broker("Groww")
                        .build();

                transaction.setTotalCharges(calculateTotalCharges(transaction));
                transactions.add(transaction);
            } catch (Exception e) {
                log.error("Error parsing Groww row {}: {}", i, e.getMessage());
            }
        }

        return transactions;
    }

    /**
     * Parse Upstox statement
     */
    private List<TradeTransaction> parseUpstoxStatement(Sheet sheet) {
        List<TradeTransaction> transactions = new ArrayList<>();

        int headerRowIndex = findHeaderRow(sheet, "symbol", "trade");
        if (headerRowIndex == -1) headerRowIndex = 0;

        Row headerRow = sheet.getRow(headerRowIndex);
        if (headerRow == null) return transactions;

        java.util.Map<String, Integer> columnMap = mapColumns(headerRow);

        for (int i = headerRowIndex + 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null || isRowEmpty(row)) continue;

            try {
                TradeTransaction transaction = TradeTransaction.builder()
                        .tradingSymbol(getCellValue(row, columnMap.get("symbol")))
                        .transactionType(parseTransactionType(getCellValue(row, columnMap.get("buy_sell"))))
                        .tradeDate(parseDate(getCellValue(row, columnMap.get("trade_date"))))
                        .quantity(parseInteger(getCellValue(row, columnMap.get("qty"))))
                        .price(parseBigDecimal(getCellValue(row, columnMap.get("rate"))))
                        .amount(parseBigDecimal(getCellValue(row, columnMap.get("gross_total"))))
                        .stt(parseBigDecimal(getCellValue(row, columnMap.get("stt"))))
                        .netAmount(parseBigDecimal(getCellValue(row, columnMap.get("net_total"))))
                        .assetType(TradeTransaction.AssetType.EQUITY)
                        .broker("Upstox")
                        .build();

                transaction.setTotalCharges(calculateTotalCharges(transaction));
                transactions.add(transaction);
            } catch (Exception e) {
                log.error("Error parsing Upstox row {}: {}", i, e.getMessage());
            }
        }

        return transactions;
    }

    /**
     * Find header row by looking for key columns
     */
    private int findHeaderRow(Sheet sheet, String... keywords) {
        for (int i = 0; i < Math.min(10, sheet.getLastRowNum()); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            String firstCell = getCellValue(row, 0).toLowerCase();
            for (String keyword : keywords) {
                if (firstCell.contains(keyword.toLowerCase())) {
                    return i;
                }
            }
        }
        return -1;
    }

    /**
     * Map column names to indices
     */
    private java.util.Map<String, Integer> mapColumns(Row headerRow) {
        java.util.Map<String, Integer> map = new java.util.HashMap<>();
        
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            String header = getCellValue(headerRow, i).toLowerCase()
                    .replaceAll("[^a-z0-9]", "_");
            map.put(header, i);
        }
        
        return map;
    }

    /**
     * Get cell value as string
     */
    private String getCellValue(Row row, Integer colIndex) {
        if (colIndex == null || colIndex < 0) return "";
        
        Cell cell = row.getCell(colIndex);
        if (cell == null) return "";

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toLocalDate().toString();
                }
                return String.valueOf(cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }

    /**
     * Parse transaction type
     */
    private TradeTransaction.TransactionType parseTransactionType(String value) {
        if (value == null || value.isEmpty()) return null;
        
        value = value.toUpperCase();
        if (value.contains("BUY") || value.contains("B")) {
            return TradeTransaction.TransactionType.BUY;
        } else if (value.contains("SELL") || value.contains("S")) {
            return TradeTransaction.TransactionType.SELL;
        }
        return null;
    }

    /**
     * Parse date
     */
    private LocalDate parseDate(String value) {
        if (value == null || value.isEmpty()) return null;

        for (DateTimeFormatter formatter : DATE_FORMATS) {
            try {
                return LocalDate.parse(value, formatter);
            } catch (Exception e) {
                // Try next format
            }
        }

        log.warn("Could not parse date: {}", value);
        return null;
    }

    /**
     * Parse BigDecimal
     */
    private BigDecimal parseBigDecimal(String value) {
        if (value == null || value.isEmpty()) return BigDecimal.ZERO;
        
        try {
            // Remove commas and currency symbols
            value = value.replaceAll("[,₹$]", "").trim();
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            log.warn("Could not parse number: {}", value);
            return BigDecimal.ZERO;
        }
    }

    /**
     * Parse Integer
     */
    private Integer parseInteger(String value) {
        if (value == null || value.isEmpty()) return 0;
        
        try {
            return Integer.parseInt(value.replaceAll("[,]", "").trim());
        } catch (NumberFormatException e) {
            log.warn("Could not parse integer: {}", value);
            return 0;
        }
    }

    /**
     * Check if row is empty
     */
    private boolean isRowEmpty(Row row) {
        for (int i = 0; i < row.getLastCellNum(); i++) {
            Cell cell = row.getCell(i);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                return false;
            }
        }
        return true;
    }

    /**
     * Calculate total charges
     */
    private BigDecimal calculateTotalCharges(TradeTransaction transaction) {
        BigDecimal total = BigDecimal.ZERO;
        
        if (transaction.getBrokerage() != null) total = total.add(transaction.getBrokerage());
        if (transaction.getStt() != null) total = total.add(transaction.getStt());
        if (transaction.getExchangeTurnover() != null) total = total.add(transaction.getExchangeTurnover());
        if (transaction.getSebiTurnover() != null) total = total.add(transaction.getSebiTurnover());
        if (transaction.getGst() != null) total = total.add(transaction.getGst());
        if (transaction.getStampDuty() != null) total = total.add(transaction.getStampDuty());
        
        return total;
    }
}

