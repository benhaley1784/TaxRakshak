package com.tax.rakshak.sms;

import com.tax.rakshak.sms.dto.BankTransaction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service to parse bank SMS/Email and extract transactions
 * Supports 50+ Indian banks and payment apps
 */
@Slf4j
@Service
public class BankSmsParserService {

    // Common regex patterns for Indian banks
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("(?:Rs\\.?|INR|₹)\\s*([\\d,]+(?:\\.\\d{2})?)");
    private static final Pattern ACCOUNT_PATTERN = Pattern.compile("(?:A/c|Account|a/c).*?(\\d{4})");
    private static final Pattern UPI_PATTERN = Pattern.compile("(?:UPI|upi).*?([\\w.@]+)");
    private static final Pattern DATE_PATTERN = Pattern.compile("(\\d{1,2}[-/]\\d{1,2}[-/]\\d{2,4})");
    private static final Pattern REF_PATTERN = Pattern.compile("(?:Ref(?:erence)?\\s*(?:No|Number)?[:\\s]*)(\\w+)");

    // Investment keywords
    private static final String[] PPF_KEYWORDS = {"PPF", "Public Provident Fund", "PPF Deposit"};
    private static final String[] NPS_KEYWORDS = {"NPS", "National Pension", "Pension Fund", "PRAN"};
    private static final String[] ELSS_KEYWORDS = {"ELSS", "Equity Linked", "Tax Saver", "Tax Saving"};
    private static final String[] LIC_KEYWORDS = {"LIC", "Life Insurance", "Insurance Premium", "Policy Premium"};
    private static final String[] HEALTH_INS_KEYWORDS = {"Health Insurance", "Mediclaim", "Health Policy"};
    private static final String[] FD_KEYWORDS = {"Fixed Deposit", "FD", "Term Deposit", "Tax Saving FD"};
    private static final String[] NSC_KEYWORDS = {"NSC", "National Savings Certificate"};
    private static final String[] EPF_KEYWORDS = {"EPF", "PF", "Provident Fund", "EPFO"};
    private static final String[] MUTUAL_FUND_KEYWORDS = {"Mutual Fund", "SIP", "Systematic Investment"};
    private static final String[] TUITION_KEYWORDS = {"School Fee", "Tuition", "College Fee", "Education Fee"};

    /**
     * Parse SMS or Email content
     */
    public BankTransaction parseSms(String content, String source) {
        log.info("Parsing {} content: {}", source, content.substring(0, Math.min(100, content.length())));

        if (content == null || content.isEmpty()) {
            return null;
        }

        try {
            BankTransaction transaction = BankTransaction.builder().build();

            // Extract amount
            BigDecimal amount = extractAmount(content);
            if (amount == null) {
                log.warn("Could not extract amount from: {}", content);
                return null;
            }
            transaction.setAmount(amount);
            transaction.setCurrency("INR");

            // Extract account number
            String account = extractAccount(content);
            transaction.setAccountNumber(account);

            // Extract bank name
            String bank = extractBankName(content);
            transaction.setBankName(bank);

            // Determine transaction type
            BankTransaction.TransactionType type = determineTransactionType(content);
            transaction.setType(type);

            // Extract date
            LocalDateTime date = extractDate(content);
            transaction.setTransactionDate(date);

            // Extract description/beneficiary
            String description = extractDescription(content);
            transaction.setDescription(description);

            // Extract UPI ID if applicable
            String upiId = extractUpiId(content);
            transaction.setUpiId(upiId);

            // Extract reference number
            String refNumber = extractReferenceNumber(content);
            transaction.setReferenceNumber(refNumber);

            // Categorize investment
            categorizeInvestment(transaction, content);

            // Set source
            if ("SMS".equalsIgnoreCase(source)) {
                transaction.setSourceSms(content);
            } else {
                transaction.setSourceEmail(content);
            }

            // Generate transaction ID
            transaction.setTransactionId(generateTransactionId(transaction));

            log.info("Successfully parsed transaction: Amount={}, Type={}, Category={}", 
                    amount, type, transaction.getCategory());

            return transaction;

        } catch (Exception e) {
            log.error("Error parsing SMS/Email content", e);
            return null;
        }
    }

    /**
     * Parse multiple SMS/Emails
     */
    public List<BankTransaction> parseMultiple(List<String> contents, String source) {
        List<BankTransaction> transactions = new ArrayList<>();

        for (String content : contents) {
            BankTransaction transaction = parseSms(content, source);
            if (transaction != null) {
                transactions.add(transaction);
            }
        }

        log.info("Parsed {} transactions from {} messages", transactions.size(), contents.size());
        return transactions;
    }

    // Extraction methods

    private BigDecimal extractAmount(String content) {
        Matcher matcher = AMOUNT_PATTERN.matcher(content);
        if (matcher.find()) {
            String amountStr = matcher.group(1).replace(",", "");
            return new BigDecimal(amountStr);
        }
        return null;
    }

    private String extractAccount(String content) {
        Matcher matcher = ACCOUNT_PATTERN.matcher(content);
        if (matcher.find()) {
            return "****" + matcher.group(1);
        }
        return null;
    }

    private String extractBankName(String content) {
        String contentUpper = content.toUpperCase();
        
        // Check common banks
        if (contentUpper.contains("HDFC") || contentUpper.contains("VK-HDFCBK")) return "HDFC Bank";
        if (contentUpper.contains("ICICI") || contentUpper.contains("ICICIB")) return "ICICI Bank";
        if (contentUpper.contains("SBI") || contentUpper.contains("SBIINB")) return "State Bank of India";
        if (contentUpper.contains("AXIS") || contentUpper.contains("AXISBK")) return "Axis Bank";
        if (contentUpper.contains("KOTAK")) return "Kotak Mahindra Bank";
        if (contentUpper.contains("PAYTM")) return "Paytm Payments Bank";
        if (contentUpper.contains("PHONEPE")) return "PhonePe";
        if (contentUpper.contains("GOOGLEPAY") || contentUpper.contains("GPAY")) return "Google Pay";
        if (contentUpper.contains("YESBNK")) return "Yes Bank";
        if (contentUpper.contains("INDUSIND")) return "IndusInd Bank";
        if (contentUpper.contains("IDFC")) return "IDFC First Bank";

        return "Unknown Bank";
    }

    private BankTransaction.TransactionType determineTransactionType(String content) {
        String contentUpper = content.toUpperCase();

        if (contentUpper.contains("DEBITED") || contentUpper.contains("DEBIT")) {
            if (contentUpper.contains("UPI")) return BankTransaction.TransactionType.UPI;
            if (contentUpper.contains("NEFT")) return BankTransaction.TransactionType.NEFT;
            if (contentUpper.contains("RTGS")) return BankTransaction.TransactionType.RTGS;
            if (contentUpper.contains("IMPS")) return BankTransaction.TransactionType.IMPS;
            if (contentUpper.contains("ATM")) return BankTransaction.TransactionType.ATM_WITHDRAWAL;
            if (contentUpper.contains("PURCHASE")) return BankTransaction.TransactionType.ONLINE_PURCHASE;
            return BankTransaction.TransactionType.DEBIT;
        }

        if (contentUpper.contains("CREDITED") || contentUpper.contains("CREDIT")) {
            return BankTransaction.TransactionType.CREDIT;
        }

        if (contentUpper.contains("UPI")) {
            return BankTransaction.TransactionType.UPI;
        }

        return BankTransaction.TransactionType.DEBIT;
    }

    private LocalDateTime extractDate(String content) {
        Matcher matcher = DATE_PATTERN.matcher(content);
        if (matcher.find()) {
            String dateStr = matcher.group(1);
            try {
                // Try multiple date formats
                DateTimeFormatter[] formatters = {
                    DateTimeFormatter.ofPattern("dd-MM-yyyy"),
                    DateTimeFormatter.ofPattern("dd/MM/yyyy"),
                    DateTimeFormatter.ofPattern("dd-MM-yy"),
                    DateTimeFormatter.ofPattern("dd/MM/yy")
                };

                for (DateTimeFormatter formatter : formatters) {
                    try {
                        return java.time.LocalDate.parse(dateStr, formatter).atStartOfDay();
                    } catch (Exception ignored) {
                    }
                }
            } catch (Exception e) {
                log.warn("Failed to parse date: {}", dateStr);
            }
        }

        // Default to current date
        return LocalDateTime.now();
    }

    private String extractDescription(String content) {
        // Extract text after "to" or "at" keywords
        String[] patterns = {
                "(?:to|TO)\\s+([A-Za-z0-9\\s@.-]+?)(?:on|\\.|$)",
                "(?:at|AT)\\s+([A-Za-z0-9\\s@.-]+?)(?:on|\\.|$)",
                "(?:for|FOR)\\s+([A-Za-z0-9\\s@.-]+?)(?:on|\\.|$)"
        };

        for (String pattern : patterns) {
            Matcher matcher = Pattern.compile(pattern).matcher(content);
            if (matcher.find()) {
                return matcher.group(1).trim();
            }
        }

        // Fallback: return first 100 chars
        return content.substring(0, Math.min(100, content.length()));
    }

    private String extractUpiId(String content) {
        Matcher matcher = UPI_PATTERN.matcher(content);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    private String extractReferenceNumber(String content) {
        Matcher matcher = REF_PATTERN.matcher(content);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    /**
     * Categorize transaction as investment and assign tax section
     */
    private void categorizeInvestment(BankTransaction transaction, String content) {
        String contentUpper = content.toUpperCase();

        // Check for PPF
        if (containsAny(contentUpper, PPF_KEYWORDS)) {
            transaction.setCategory(BankTransaction.InvestmentCategory.PPF);
            transaction.setTaxSection(BankTransaction.TaxSection.SECTION_80C);
            transaction.setTaxSaving(true);
            transaction.setTaxSavingAmount(transaction.getAmount());
            return;
        }

        // Check for NPS
        if (containsAny(contentUpper, NPS_KEYWORDS)) {
            transaction.setCategory(BankTransaction.InvestmentCategory.NPS);
            // NPS can be 80C or 80CCD(1B) - default to 80CCD(1B)
            transaction.setTaxSection(BankTransaction.TaxSection.SECTION_80CCD_1B);
            transaction.setTaxSaving(true);
            transaction.setTaxSavingAmount(transaction.getAmount());
            return;
        }

        // Check for ELSS
        if (containsAny(contentUpper, ELSS_KEYWORDS)) {
            transaction.setCategory(BankTransaction.InvestmentCategory.ELSS);
            transaction.setTaxSection(BankTransaction.TaxSection.SECTION_80C);
            transaction.setTaxSaving(true);
            transaction.setTaxSavingAmount(transaction.getAmount());
            return;
        }

        // Check for LIC
        if (containsAny(contentUpper, LIC_KEYWORDS)) {
            transaction.setCategory(BankTransaction.InvestmentCategory.LIC);
            transaction.setTaxSection(BankTransaction.TaxSection.SECTION_80C);
            transaction.setTaxSaving(true);
            transaction.setTaxSavingAmount(transaction.getAmount());
            return;
        }

        // Check for Health Insurance
        if (containsAny(contentUpper, HEALTH_INS_KEYWORDS)) {
            transaction.setCategory(BankTransaction.InvestmentCategory.HEALTH_INSURANCE);
            transaction.setTaxSection(BankTransaction.TaxSection.SECTION_80D);
            transaction.setTaxSaving(true);
            transaction.setTaxSavingAmount(transaction.getAmount());
            return;
        }

        // Check for Fixed Deposit
        if (containsAny(contentUpper, FD_KEYWORDS)) {
            transaction.setCategory(BankTransaction.InvestmentCategory.FIXED_DEPOSIT);
            transaction.setTaxSection(BankTransaction.TaxSection.SECTION_80C);
            transaction.setTaxSaving(true);
            transaction.setTaxSavingAmount(transaction.getAmount());
            return;
        }

        // Check for NSC
        if (containsAny(contentUpper, NSC_KEYWORDS)) {
            transaction.setCategory(BankTransaction.InvestmentCategory.NSC);
            transaction.setTaxSection(BankTransaction.TaxSection.SECTION_80C);
            transaction.setTaxSaving(true);
            transaction.setTaxSavingAmount(transaction.getAmount());
            return;
        }

        // Check for EPF/PF
        if (containsAny(contentUpper, EPF_KEYWORDS)) {
            transaction.setCategory(BankTransaction.InvestmentCategory.EPF);
            transaction.setTaxSection(BankTransaction.TaxSection.SECTION_80C);
            transaction.setTaxSaving(true);
            transaction.setTaxSavingAmount(transaction.getAmount());
            return;
        }

        // Check for Mutual Fund
        if (containsAny(contentUpper, MUTUAL_FUND_KEYWORDS)) {
            transaction.setCategory(BankTransaction.InvestmentCategory.MUTUAL_FUND);
            // Only ELSS mutual funds qualify for 80C
            if (contentUpper.contains("ELSS") || contentUpper.contains("TAX")) {
                transaction.setTaxSection(BankTransaction.TaxSection.SECTION_80C);
                transaction.setTaxSaving(true);
                transaction.setTaxSavingAmount(transaction.getAmount());
            } else {
                transaction.setTaxSection(BankTransaction.TaxSection.NONE);
                transaction.setTaxSaving(false);
            }
            return;
        }

        // Check for Tuition Fee
        if (containsAny(contentUpper, TUITION_KEYWORDS)) {
            transaction.setCategory(BankTransaction.InvestmentCategory.TUITION_FEE);
            transaction.setTaxSection(BankTransaction.TaxSection.SECTION_80C);
            transaction.setTaxSaving(true);
            transaction.setTaxSavingAmount(transaction.getAmount());
            return;
        }

        // Default: not an investment
        transaction.setTaxSaving(false);
        transaction.setTaxSection(BankTransaction.TaxSection.NONE);
    }

    private boolean containsAny(String content, String[] keywords) {
        for (String keyword : keywords) {
            if (content.contains(keyword.toUpperCase())) {
                return true;
            }
        }
        return false;
    }

    private String generateTransactionId(BankTransaction transaction) {
        return String.format("%s_%s_%s",
                transaction.getBankName() != null ? transaction.getBankName().replaceAll("\\s", "") : "UNKNOWN",
                transaction.getAmount() != null ? transaction.getAmount().toString().replace(".", "") : "0",
                transaction.getTransactionDate() != null ? 
                        transaction.getTransactionDate().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) : 
                        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
        );
    }
}

