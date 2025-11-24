package com.tax.rakshak.ais;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tax.rakshak.document.Document;
import com.tax.rakshak.exception.BusinessException;
import com.tax.rakshak.exception.ResourceNotFoundException;
import com.tax.rakshak.service.FileStorageService;
import com.tax.rakshak.user.User;
import com.tax.rakshak.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Implementation of AIS/TIS parsing service
 * Supports both JSON (from IT portal) and PDF formats
 * Handles 2025-26 schema with VDA support
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AisParsingServiceImpl implements AisParsingService {

    private final AisDataRepository aisDataRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public AisData parseAis(Document document, String username) throws Exception {
        log.info("Starting AIS parsing for document ID: {}", document.getId());

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        // Retrieve file
        byte[] fileBytes = fileStorageService.retrieveFile(
                document.getStoredFilename(),
                document.getEncrypted()
        );

        // Detect file type
        String fileName = document.getOriginalFilename().toLowerCase();
        if (fileName.endsWith(".json")) {
            String jsonContent = new String(fileBytes);
            return parseAisJson(jsonContent, username);
        } else if (fileName.endsWith(".pdf")) {
            return parseAisPdf(fileBytes, username);
        } else {
            throw new BusinessException("Unsupported file format. Only JSON and PDF are supported.", "UNSUPPORTED_FORMAT");
        }
    }

    @Override
    @Transactional
    public AisData parseAisJson(String jsonContent, String username) throws Exception {
        log.info("Parsing AIS from JSON for user: {}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        StringBuilder parsingLogs = new StringBuilder();
        StringBuilder parsingErrors = new StringBuilder();
        StringBuilder parsingWarnings = new StringBuilder();

        parsingLogs.append(String.format("[%s] Starting AIS JSON parsing\n", LocalDateTime.now()));

        try {
            JsonNode root = objectMapper.readTree(jsonContent);

            // Initialize AIS data
            AisData aisData = AisData.builder()
                    .user(user)
                    .sourceType(AisSourceType.JSON)
                    .parsingMethod("JSON")
                    .parsingStatus("PENDING")
                    .parsedAt(LocalDateTime.now())
                    .build();

            // Extract taxpayer details
            extractTaxpayerDetails(root, aisData, parsingLogs);

            // Extract financial/assessment year
            extractYears(root, aisData, parsingLogs);

            // Detect AIS version (2025-26 has VDA section)
            detectAisVersion(root, aisData, parsingLogs);

            // Extract TDS entries
            extractTdsEntries(root, aisData, parsingLogs, parsingErrors);

            // Extract TCS entries
            extractTcsEntries(root, aisData, parsingLogs, parsingErrors);

            // Extract SFT entries
            extractSftEntries(root, aisData, parsingLogs, parsingErrors);

            // Extract Capital Gains
            extractCapitalGains(root, aisData, parsingLogs, parsingErrors);

            // Extract Interest Income
            extractInterestIncome(root, aisData, parsingLogs, parsingErrors);

            // Extract Dividend Income
            extractDividendIncome(root, aisData, parsingLogs, parsingErrors);

            // Extract VDA entries (2025-26 schema)
            if ("2025-26".equals(aisData.getAisVersion()) || root.has("vdaData") || root.has("virtualDigitalAssets")) {
                extractVdaEntries(root, aisData, parsingLogs, parsingErrors);
            }

            // Calculate summary totals
            calculateSummaryTotals(aisData, parsingLogs);

            // Calculate confidence and status
            int sectionsExtracted = countExtractedSections(aisData);
            int totalSections = 7; // TDS, TCS, SFT, Capital Gains, Interest, Dividend, VDA
            double confidence = (double) sectionsExtracted / totalSections;

            aisData.setConfidenceScore(BigDecimal.valueOf(confidence));
            aisData.setSectionsExtracted(sectionsExtracted);
            aisData.setSectionsFailed(totalSections - sectionsExtracted);

            if (confidence >= 0.8) {
                aisData.setParsingStatus("SUCCESS");
            } else if (confidence >= 0.5) {
                aisData.setParsingStatus("PARTIAL");
                parsingWarnings.append(String.format("Partial parsing: %.0f%% sections extracted\n", confidence * 100));
            } else {
                aisData.setParsingStatus("FAILED");
                parsingErrors.append(String.format("Low confidence: %.0f%%\n", confidence * 100));
            }

            parsingLogs.append(String.format("[%s] Parsing complete: %s (%.0f%% confidence)\n",
                    LocalDateTime.now(), aisData.getParsingStatus(), confidence * 100));

            // Save logs
            aisData.setParsingLogs(parsingLogs.toString());
            aisData.setParsingErrors(parsingErrors.toString());
            aisData.setParsingWarnings(parsingWarnings.toString());

            // Save to database
            AisData saved = aisDataRepository.save(aisData);

            log.info("AIS JSON parsing completed. ID: {}, Status: {}", saved.getId(), saved.getParsingStatus());
            return saved;

        } catch (Exception e) {
            log.error("AIS JSON parsing failed: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    @Transactional
    public AisData parseAisPdf(byte[] pdfBytes, String username) throws Exception {
        log.info("Parsing AIS from PDF for user: {}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        StringBuilder parsingLogs = new StringBuilder();
        StringBuilder parsingErrors = new StringBuilder();
        StringBuilder parsingWarnings = new StringBuilder();

        parsingLogs.append(String.format("[%s] Starting AIS PDF parsing\n", LocalDateTime.now()));

        try {
            File tempFile = createTempFile(pdfBytes);
            PDDocument pdDocument = Loader.loadPDF(tempFile);

            try {
                // Extract text
                PDFTextStripper stripper = new PDFTextStripper();
                String extractedText = stripper.getText(pdDocument);
                parsingLogs.append(String.format("[%s] PDF text extraction: %d characters\n",
                        LocalDateTime.now(), extractedText.length()));

                // Initialize AIS data
                AisData aisData = AisData.builder()
                        .user(user)
                        .sourceType(AisSourceType.PDF)
                        .parsingMethod("PDF")
                        .parsingStatus("PENDING")
                        .parsedAt(LocalDateTime.now())
                        .build();

                // Extract details using regex patterns
                extractTaxpayerDetailsFromPdf(extractedText, aisData, parsingLogs);
                extractYearsFromPdf(extractedText, aisData, parsingLogs);
                extractTdsFromPdf(extractedText, aisData, parsingLogs, parsingErrors);
                extractTcsFromPdf(extractedText, aisData, parsingLogs, parsingErrors);

                // Calculate confidence
                int sectionsExtracted = countExtractedSections(aisData);
                int totalSections = 7;
                double confidence = (double) sectionsExtracted / totalSections;

                aisData.setConfidenceScore(BigDecimal.valueOf(confidence));
                aisData.setSectionsExtracted(sectionsExtracted);
                aisData.setSectionsFailed(totalSections - sectionsExtracted);

                if (confidence >= 0.5) {
                    aisData.setParsingStatus("PARTIAL");
                    parsingWarnings.append("PDF parsing has limited accuracy. Please verify data.\n");
                } else {
                    aisData.setParsingStatus("FAILED");
                    parsingErrors.append("Insufficient data extracted from PDF\n");
                }

                // Save logs
                aisData.setParsingLogs(parsingLogs.toString());
                aisData.setParsingErrors(parsingErrors.toString());
                aisData.setParsingWarnings(parsingWarnings.toString());

                // Save to database
                AisData saved = aisDataRepository.save(aisData);

                log.info("AIS PDF parsing completed. ID: {}, Status: {}", saved.getId(), saved.getParsingStatus());
                return saved;

            } finally {
                pdDocument.close();
                tempFile.delete();
            }

        } catch (Exception e) {
            log.error("AIS PDF parsing failed: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    @Transactional
    public AisData reparseAis(Long aisId, String username) throws Exception {
        AisData existingAis = aisDataRepository.findById(aisId)
                .orElseThrow(() -> new ResourceNotFoundException("AisData", "id", aisId));

        aisDataRepository.delete(existingAis);

        if (existingAis.getDocument() != null) {
            return parseAis(existingAis.getDocument(), username);
        } else {
            throw new BusinessException("No document associated with this AIS data", "NO_DOCUMENT");
        }
    }

    @Override
    @Transactional
    public AisData verifyAisData(Long aisId, String username) throws Exception {
        AisData aisData = aisDataRepository.findById(aisId)
                .orElseThrow(() -> new ResourceNotFoundException("AisData", "id", aisId));

        aisData.setIsVerified(true);
        return aisDataRepository.save(aisData);
    }

    // Helper methods

    private void extractTaxpayerDetails(JsonNode root, AisData aisData, StringBuilder logs) {
        try {
            JsonNode taxpayer = root.path("taxpayerDetails");
            if (!taxpayer.isMissingNode()) {
                aisData.setPan(taxpayer.path("pan").asText(null));
                aisData.setTaxpayerName(taxpayer.path("name").asText(null));
                aisData.setMobileNumber(taxpayer.path("mobile").asText(null));
                aisData.setEmailId(taxpayer.path("email").asText(null));
                aisData.setDob(taxpayer.path("dob").asText(null));
                aisData.setAddress(taxpayer.path("address").asText(null));
                logs.append("✓ Taxpayer details extracted\n");
            }
        } catch (Exception e) {
            logs.append(String.format("Error extracting taxpayer details: %s\n", e.getMessage()));
        }
    }

    private void extractYears(JsonNode root, AisData aisData, StringBuilder logs) {
        try {
            aisData.setFinancialYear(root.path("financialYear").asText(null));
            aisData.setAssessmentYear(root.path("assessmentYear").asText(null));
            logs.append(String.format("✓ Years extracted: FY %s, AY %s\n",
                    aisData.getFinancialYear(), aisData.getAssessmentYear()));
        } catch (Exception e) {
            logs.append(String.format("Error extracting years: %s\n", e.getMessage()));
        }
    }

    private void detectAisVersion(JsonNode root, AisData aisData, StringBuilder logs) {
        if (root.has("vdaData") || root.has("virtualDigitalAssets") || root.has("version")) {
            aisData.setAisVersion("2025-26");
            logs.append("✓ AIS Version: 2025-26 (VDA support detected)\n");
        } else {
            aisData.setAisVersion("2024-25");
            logs.append("✓ AIS Version: 2024-25\n");
        }
    }

    private void extractTdsEntries(JsonNode root, AisData aisData, StringBuilder logs, StringBuilder errors) {
        try {
            JsonNode tdsArray = root.path("tdsData");
            if (tdsArray.isArray()) {
                for (JsonNode tdsNode : tdsArray) {
                    AisTdsEntry entry = AisTdsEntry.builder()
                            .deductorName(tdsNode.path("deductorName").asText(null))
                            .deductorTan(tdsNode.path("deductorTan").asText(null))
                            .deductorPan(tdsNode.path("deductorPan").asText(null))
                            .sectionCode(TdsSection.fromCode(tdsNode.path("section").asText(null)))
                            .transactionDate(tdsNode.path("transactionDate").asText(null))
                            .grossAmount(parseBigDecimal(tdsNode.path("grossAmount")))
                            .tdsAmount(parseBigDecimal(tdsNode.path("tdsAmount")))
                            .challanNumber(tdsNode.path("challanNumber").asText(null))
                            .acknowledgmentNumber(tdsNode.path("acknowledgmentNumber").asText(null))
                            .build();
                    aisData.addTdsEntry(entry);
                }
                logs.append(String.format("✓ TDS entries extracted: %d\n", tdsArray.size()));
            }
        } catch (Exception e) {
            errors.append(String.format("Error extracting TDS entries: %s\n", e.getMessage()));
        }
    }

    private void extractTcsEntries(JsonNode root, AisData aisData, StringBuilder logs, StringBuilder errors) {
        try {
            JsonNode tcsArray = root.path("tcsData");
            if (tcsArray.isArray()) {
                for (JsonNode tcsNode : tcsArray) {
                    AisTcsEntry entry = AisTcsEntry.builder()
                            .collectorName(tcsNode.path("collectorName").asText(null))
                            .collectorTan(tcsNode.path("collectorTan").asText(null))
                            .sectionCode(TcsSection.fromCode(tcsNode.path("section").asText(null)))
                            .transactionDate(tcsNode.path("transactionDate").asText(null))
                            .grossAmount(parseBigDecimal(tcsNode.path("grossAmount")))
                            .tcsAmount(parseBigDecimal(tcsNode.path("tcsAmount")))
                            .challanNumber(tcsNode.path("challanNumber").asText(null))
                            .build();
                    aisData.addTcsEntry(entry);
                }
                logs.append(String.format("✓ TCS entries extracted: %d\n", tcsArray.size()));
            }
        } catch (Exception e) {
            errors.append(String.format("Error extracting TCS entries: %s\n", e.getMessage()));
        }
    }

    private void extractSftEntries(JsonNode root, AisData aisData, StringBuilder logs, StringBuilder errors) {
        try {
            JsonNode sftArray = root.path("sftData");
            if (sftArray.isArray()) {
                for (JsonNode sftNode : sftArray) {
                    AisSftEntry entry = AisSftEntry.builder()
                            .reporterName(sftNode.path("reporterName").asText(null))
                            .reporterType(mapToSftReporterType(sftNode.path("reporterType").asText(null)))
                            .transactionType(mapToSftTransactionType(sftNode.path("transactionType").asText(null)))
                            .transactionDate(sftNode.path("transactionDate").asText(null))
                            .transactionAmount(parseBigDecimal(sftNode.path("amount")))
                            .accountNumber(sftNode.path("accountNumber").asText(null))
                            .build();
                    aisData.addSftEntry(entry);
                }
                logs.append(String.format("✓ SFT entries extracted: %d\n", sftArray.size()));
            }
        } catch (Exception e) {
            errors.append(String.format("Error extracting SFT entries: %s\n", e.getMessage()));
        }
    }

    private void extractCapitalGains(JsonNode root, AisData aisData, StringBuilder logs, StringBuilder errors) {
        try {
            JsonNode cgArray = root.path("capitalGains");
            if (cgArray.isArray()) {
                for (JsonNode cgNode : cgArray) {
                    AisCapitalGains entry = AisCapitalGains.builder()
                            .transactionType(mapToCapitalGainType(cgNode.path("type").asText(null)))
                            .assetType(mapToAssetType(cgNode.path("assetType").asText(null)))
                            .buyerSellerName(cgNode.path("counterpartyName").asText(null))
                            .buyerSellerPan(cgNode.path("counterpartyPan").asText(null))
                            .transactionDate(cgNode.path("transactionDate").asText(null))
                            .saleValue(parseBigDecimal(cgNode.path("saleValue")))
                            .purchaseValue(parseBigDecimal(cgNode.path("purchaseValue")))
                            .capitalGain(parseBigDecimal(cgNode.path("capitalGain")))
                            .isStcg(cgNode.path("isSTCG").asBoolean(false))
                            .isLtcg(cgNode.path("isLTCG").asBoolean(false))
                            .build();
                    aisData.addCapitalGains(entry);
                }
                logs.append(String.format("✓ Capital Gains entries extracted: %d\n", cgArray.size()));
            }
        } catch (Exception e) {
            errors.append(String.format("Error extracting Capital Gains: %s\n", e.getMessage()));
        }
    }

    private void extractInterestIncome(JsonNode root, AisData aisData, StringBuilder logs, StringBuilder errors) {
        try {
            JsonNode interestArray = root.path("interestIncome");
            if (interestArray.isArray()) {
                for (JsonNode interestNode : interestArray) {
                    AisInterestIncome entry = AisInterestIncome.builder()
                            .payerName(interestNode.path("payerName").asText(null))
                            .payerPan(interestNode.path("payerPan").asText(null))
                            .sourceType(mapToInterestSourceType(interestNode.path("sourceType").asText(null)))
                            .interestAmount(parseBigDecimal(interestNode.path("interestAmount")))
                            .tdsDeducted(parseBigDecimal(interestNode.path("tdsDeducted")))
                            .accountNumber(interestNode.path("accountNumber").asText(null))
                            .period(interestNode.path("period").asText(null))
                            .build();
                    aisData.addInterestIncome(entry);
                }
                logs.append(String.format("✓ Interest Income entries extracted: %d\n", interestArray.size()));
            }
        } catch (Exception e) {
            errors.append(String.format("Error extracting Interest Income: %s\n", e.getMessage()));
        }
    }

    private void extractDividendIncome(JsonNode root, AisData aisData, StringBuilder logs, StringBuilder errors) {
        try {
            JsonNode dividendArray = root.path("dividendIncome");
            if (dividendArray.isArray()) {
                for (JsonNode dividendNode : dividendArray) {
                    AisDividendIncome entry = AisDividendIncome.builder()
                            .payerName(dividendNode.path("payerName").asText(null))
                            .payerPan(dividendNode.path("payerPan").asText(null))
                            .sourceType(mapToDividendSourceType(dividendNode.path("sourceType").asText(null)))
                            .dividendAmount(parseBigDecimal(dividendNode.path("dividendAmount")))
                            .tdsDeducted(parseBigDecimal(dividendNode.path("tdsDeducted")))
                            .period(dividendNode.path("period").asText(null))
                            .build();
                    aisData.addDividendIncome(entry);
                }
                logs.append(String.format("✓ Dividend Income entries extracted: %d\n", dividendArray.size()));
            }
        } catch (Exception e) {
            errors.append(String.format("Error extracting Dividend Income: %s\n", e.getMessage()));
        }
    }

    private void extractVdaEntries(JsonNode root, AisData aisData, StringBuilder logs, StringBuilder errors) {
        try {
            JsonNode vdaArray = root.path("vdaData").isMissingNode() ?
                    root.path("virtualDigitalAssets") : root.path("vdaData");

            if (vdaArray.isArray()) {
                for (JsonNode vdaNode : vdaArray) {
                    AisVdaEntry entry = AisVdaEntry.builder()
                            .exchangeName(vdaNode.path("exchangeName").asText(null))
                            .exchangePan(vdaNode.path("exchangePan").asText(null))
                            .vdaType(mapToVdaType(vdaNode.path("vdaType").asText(null)))
                            .transactionType(mapToVdaTransactionType(vdaNode.path("transactionType").asText(null)))
                            .transactionDate(vdaNode.path("transactionDate").asText(null))
                            .transactionAmount(parseBigDecimal(vdaNode.path("amount")))
                            .vdaQuantity(parseBigDecimal(vdaNode.path("quantity")))
                            .vdaPricePerUnit(parseBigDecimal(vdaNode.path("pricePerUnit")))
                            .tdsDeducted(parseBigDecimal(vdaNode.path("tdsDeducted")))
                            .gainLoss(parseBigDecimal(vdaNode.path("gainLoss")))
                            .build();
                    aisData.addVdaEntry(entry);
                }
                logs.append(String.format("✓ VDA entries extracted: %d (2025-26 schema)\n", vdaArray.size()));
            }
        } catch (Exception e) {
            errors.append(String.format("Error extracting VDA entries: %s\n", e.getMessage()));
        }
    }

    private void calculateSummaryTotals(AisData aisData, StringBuilder logs) {
        // Calculate total TDS
        BigDecimal totalTds = aisData.getTdsEntries().stream()
                .map(AisTdsEntry::getTdsAmount)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        aisData.setTotalTds(totalTds);

        // Calculate total TCS
        BigDecimal totalTcs = aisData.getTcsEntries().stream()
                .map(AisTcsEntry::getTcsAmount)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        aisData.setTotalTcs(totalTcs);

        // Calculate total Interest Income
        BigDecimal totalInterest = aisData.getInterestIncomeEntries().stream()
                .map(AisInterestIncome::getInterestAmount)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        aisData.setTotalInterestIncome(totalInterest);

        // Calculate total Dividend Income
        BigDecimal totalDividend = aisData.getDividendIncomeEntries().stream()
                .map(AisDividendIncome::getDividendAmount)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        aisData.setTotalDividendIncome(totalDividend);

        // Calculate total Capital Gains
        BigDecimal totalCapitalGains = aisData.getCapitalGainsEntries().stream()
                .map(AisCapitalGains::getCapitalGain)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        aisData.setTotalCapitalGains(totalCapitalGains);

        // Calculate total VDA income (2025-26)
        BigDecimal totalVdaIncome = aisData.getVdaEntries().stream()
                .map(AisVdaEntry::getGainLoss)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        aisData.setTotalVdaIncome(totalVdaIncome);

        // Calculate total VDA TDS
        BigDecimal totalVdaTds = aisData.getVdaEntries().stream()
                .map(AisVdaEntry::getTdsDeducted)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        aisData.setTotalVdaTds(totalVdaTds);

        // Set SFT count
        aisData.setTotalSftCount(aisData.getSftEntries().size());

        logs.append(String.format("✓ Summary totals calculated: TDS=%.2f, TCS=%.2f, Interest=%.2f, Dividend=%.2f, CG=%.2f, VDA=%.2f\n",
                totalTds, totalTcs, totalInterest, totalDividend, totalCapitalGains, totalVdaIncome));
    }

    private int countExtractedSections(AisData aisData) {
        int count = 0;
        if (!aisData.getTdsEntries().isEmpty()) count++;
        if (!aisData.getTcsEntries().isEmpty()) count++;
        if (!aisData.getSftEntries().isEmpty()) count++;
        if (!aisData.getCapitalGainsEntries().isEmpty()) count++;
        if (!aisData.getInterestIncomeEntries().isEmpty()) count++;
        if (!aisData.getDividendIncomeEntries().isEmpty()) count++;
        if (!aisData.getVdaEntries().isEmpty()) count++;
        return count;
    }

    // PDF extraction helpers
    private void extractTaxpayerDetailsFromPdf(String text, AisData aisData, StringBuilder logs) {
        Pattern panPattern = Pattern.compile("PAN[:\\s]*([A-Z]{5}[0-9]{4}[A-Z])", Pattern.CASE_INSENSITIVE);
        Matcher panMatcher = panPattern.matcher(text);
        if (panMatcher.find()) {
            aisData.setPan(panMatcher.group(1).toUpperCase());
            logs.append("✓ PAN extracted from PDF\n");
        }
    }

    private void extractYearsFromPdf(String text, AisData aisData, StringBuilder logs) {
        Pattern fyPattern = Pattern.compile("Financial Year[:\\s]*(\\d{4}-\\d{4})", Pattern.CASE_INSENSITIVE);
        Matcher fyMatcher = fyPattern.matcher(text);
        if (fyMatcher.find()) {
            aisData.setFinancialYear(fyMatcher.group(1));
            logs.append("✓ Financial Year extracted from PDF\n");
        }
    }

    private void extractTdsFromPdf(String text, AisData aisData, StringBuilder logs, StringBuilder errors) {
        // Basic PDF parsing - limited accuracy
        Pattern tdsPattern = Pattern.compile("TDS[^0-9]*([0-9,]+\\.?[0-9]*)", Pattern.CASE_INSENSITIVE);
        Matcher tdsMatcher = tdsPattern.matcher(text);
        if (tdsMatcher.find()) {
            BigDecimal totalTds = parseBigDecimal(tdsMatcher.group(1));
            aisData.setTotalTds(totalTds);
            logs.append("✓ Total TDS extracted from PDF\n");
        }
    }

    private void extractTcsFromPdf(String text, AisData aisData, StringBuilder logs, StringBuilder errors) {
        Pattern tcsPattern = Pattern.compile("TCS[^0-9]*([0-9,]+\\.?[0-9]*)", Pattern.CASE_INSENSITIVE);
        Matcher tcsMatcher = tcsPattern.matcher(text);
        if (tcsMatcher.find()) {
            BigDecimal totalTcs = parseBigDecimal(tcsMatcher.group(1));
            aisData.setTotalTcs(totalTcs);
            logs.append("✓ Total TCS extracted from PDF\n");
        }
    }

    // Mapping helpers
    private SftReporterType mapToSftReporterType(String type) {
        if (type == null) return SftReporterType.OTHER;
        String lower = type.toLowerCase();
        if (lower.contains("bank")) return SftReporterType.BANK;
        if (lower.contains("mutual")) return SftReporterType.MUTUAL_FUND;
        if (lower.contains("credit")) return SftReporterType.CREDIT_CARD;
        if (lower.contains("demat") || lower.contains("broker")) return SftReporterType.DEMAT;
        return SftReporterType.OTHER;
    }

    private SftTransactionType mapToSftTransactionType(String type) {
        if (type == null) return SftTransactionType.OTHER;
        String lower = type.toLowerCase();
        if (lower.contains("deposit") && lower.contains("cash")) return SftTransactionType.CASH_DEPOSIT;
        if (lower.contains("withdrawal")) return SftTransactionType.CASH_WITHDRAWAL;
        if (lower.contains("mutual fund")) return SftTransactionType.MUTUAL_FUND_PURCHASE;
        if (lower.contains("property")) return SftTransactionType.PROPERTY_PURCHASE;
        return SftTransactionType.OTHER;
    }

    private CapitalGainType mapToCapitalGainType(String type) {
        if (type == null) return CapitalGainType.OTHER;
        String lower = type.toLowerCase();
        if (lower.contains("equity") || lower.contains("share")) return CapitalGainType.EQUITY_SALE;
        if (lower.contains("mutual")) return CapitalGainType.MUTUAL_FUND_SALE;
        if (lower.contains("property") || lower.contains("real estate")) return CapitalGainType.PROPERTY_SALE;
        if (lower.contains("crypto") || lower.contains("vda")) return CapitalGainType.VDA_SALE;
        return CapitalGainType.OTHER;
    }

    private AssetType mapToAssetType(String type) {
        if (type == null) return AssetType.OTHER;
        String lower = type.toLowerCase();
        if (lower.contains("equity")) return AssetType.EQUITY;
        if (lower.contains("property") || lower.contains("land")) return AssetType.PROPERTY_LAND;
        if (lower.contains("crypto")) return AssetType.VDA_CRYPTO;
        if (lower.contains("nft")) return AssetType.VDA_NFT;
        return AssetType.OTHER;
    }

    private InterestSourceType mapToInterestSourceType(String type) {
        if (type == null) return InterestSourceType.OTHER;
        String lower = type.toLowerCase();
        if (lower.contains("savings")) return InterestSourceType.SAVINGS_ACCOUNT;
        if (lower.contains("fixed deposit") || lower.contains("fd")) return InterestSourceType.FIXED_DEPOSIT;
        if (lower.contains("bond")) return InterestSourceType.BONDS;
        return InterestSourceType.OTHER;
    }

    private DividendSourceType mapToDividendSourceType(String type) {
        if (type == null) return DividendSourceType.OTHER;
        String lower = type.toLowerCase();
        if (lower.contains("equity")) return DividendSourceType.EQUITY_SHARES;
        if (lower.contains("mutual")) return DividendSourceType.MUTUAL_FUND;
        if (lower.contains("bond")) return DividendSourceType.BONDS;
        return DividendSourceType.OTHER;
    }

    private VdaType mapToVdaType(String type) {
        if (type == null) return VdaType.OTHER_VDA;
        String lower = type.toLowerCase();
        if (lower.contains("crypto") || lower.contains("bitcoin") || lower.contains("ethereum")) {
            return VdaType.CRYPTOCURRENCY;
        }
        if (lower.contains("nft")) return VdaType.NFT;
        return VdaType.OTHER_VDA;
    }

    private VdaTransactionType mapToVdaTransactionType(String type) {
        if (type == null) return VdaTransactionType.OTHER;
        String lower = type.toLowerCase();
        if (lower.contains("purchase") || lower.contains("buy")) return VdaTransactionType.PURCHASE;
        if (lower.contains("sale") || lower.contains("sell")) return VdaTransactionType.SALE;
        if (lower.contains("transfer")) return VdaTransactionType.TRANSFER;
        if (lower.contains("mining")) return VdaTransactionType.MINING;
        if (lower.contains("staking")) return VdaTransactionType.STAKING_REWARD;
        if (lower.contains("airdrop")) return VdaTransactionType.AIRDROP;
        return VdaTransactionType.OTHER;
    }

    private BigDecimal parseBigDecimal(JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return null;
        }
        try {
            return new BigDecimal(node.asText().replaceAll("[,\\s]", ""));
        } catch (Exception e) {
            return null;
        }
    }

    private BigDecimal parseBigDecimal(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(value.replaceAll("[,\\s]", ""));
        } catch (Exception e) {
            return null;
        }
    }

    private File createTempFile(byte[] fileBytes) throws Exception {
        File tempFile = File.createTempFile("ais_", ".pdf");
        java.nio.file.Files.write(tempFile.toPath(), fileBytes);
        return tempFile;
    }
}

