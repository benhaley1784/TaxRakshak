package com.tax.rakshak.notice;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.tess4j.Tesseract;
import org.apache.pdfbox.Loader;  // ADD THIS IMPORT
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service to parse Income Tax Notice PDFs
 * Extracts DIN, Section, Notice Type, Dates, and Amounts
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NoticeParsingService {

    @Value("${tesseract.data.path:./tessdata}")
    private String tessDataPath;

    // Regex patterns for IT notices
    private static final Pattern DIN_PATTERN = Pattern.compile("DIN[:\\s-]*([A-Z0-9]{15,20})");
    private static final Pattern NOTICE_NUMBER_PATTERN = Pattern.compile("(?:Notice\\s+(?:No|Number)[.:\\s-]*)([A-Z0-9/-]+)");
    private static final Pattern ASSESSMENT_YEAR_PATTERN = Pattern.compile("(?:Assessment\\s+Year|A\\.?Y\\.?)[:\\s-]*(\\d{4}[-]\\d{2,4})");
    private static final Pattern SECTION_PATTERN = Pattern.compile("(?:u/s|under section|Section)[:\\s]*(\\d+[A-Z]?(?:\\([a-z0-9]+\\))?)");
    private static final Pattern DATE_PATTERN = Pattern.compile("(\\d{1,2}[-/]\\d{1,2}[-/]\\d{2,4})");
    private static final Pattern DUE_DATE_PATTERN = Pattern.compile("(?:due\\s+date|respond\\s+by|reply\\s+by|within)[:\\s]*(\\d{1,2}[-/]\\d{1,2}[-/]\\d{2,4})");
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("Rs\\.?\\s*([\\d,]+(?:\\.\\d{2})?)");
    private static final Pattern DEMAND_PATTERN = Pattern.compile("(?:demand|payable|outstanding)[:\\s]*Rs\\.?\\s*([\\d,]+(?:\\.\\d{2})?)");
    private static final Pattern PENALTY_PATTERN = Pattern.compile("(?:penalty)[:\\s]*Rs\\.?\\s*([\\d,]+(?:\\.\\d{2})?)");
    private static final Pattern INTEREST_PATTERN = Pattern.compile("(?:interest)[:\\s]*Rs\\.?\\s*([\\d,]+(?:\\.\\d{2})?)");

    /**
     * Parse notice PDF and extract all details
     */
    public Notice parseNotice(File pdfFile) throws Exception {
        log.info("Parsing notice PDF: {}", pdfFile.getName());

        String extractedText = extractTextFromPdf(pdfFile);
        
        if (extractedText == null || extractedText.trim().isEmpty()) {
            log.warn("No text extracted from PDF, trying OCR");
            extractedText = extractTextWithOCR(pdfFile);
        }

        if (extractedText == null || extractedText.trim().isEmpty()) {
            throw new Exception("Could not extract text from notice PDF");
        }

        Notice notice = Notice.builder()
                .extractedText(extractedText)
                .status(Notice.NoticeStatus.PENDING_REVIEW)
                .build();

        // Extract all fields
        extractDIN(notice, extractedText);
        extractNoticeNumber(notice, extractedText);
        extractAssessmentYear(notice, extractedText);
        extractSection(notice, extractedText);
        extractDates(notice, extractedText);
        extractAmounts(notice, extractedText);
        extractSubject(notice, extractedText);

        // Determine notice type from section
        if (notice.getSection() != null) {
            notice.setNoticeType(NoticeType.fromSection(notice.getSection()));
        } else {
            notice.setNoticeType(NoticeType.UNKNOWN);
        }

        // Calculate days to respond
        if (notice.getDueDate() != null) {
            long daysToRespond = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), notice.getDueDate());
            notice.setDaysToRespond((int) daysToRespond);
        }

        // Calculate confidence score
        double confidence = calculateConfidenceScore(notice);
        notice.setExtractionConfidence(confidence);

        log.info("Notice parsed: DIN={}, Section={}, Type={}, Confidence={}", 
                notice.getDin(), notice.getSection(), notice.getNoticeType(), confidence);

        return notice;
    }

    /**
     * Extract text from PDF using PDFBox
     */
    private String extractTextFromPdf(File pdfFile) {
        try (PDDocument document = Loader.loadPDF(pdfFile)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            log.info("Extracted {} characters from PDF", text.length());
            return text;
        } catch (Exception e) {
            log.error("Error extracting text from PDF", e);
            return null;
        }
    }

    /**
     * Extract text using Tesseract OCR (fallback)
     */
    private String extractTextWithOCR(File pdfFile) {
        try {
            Tesseract tesseract = new Tesseract();
            tesseract.setDatapath(tessDataPath);
            tesseract.setLanguage("eng");
            tesseract.setOcrEngineMode(1); // LSTM only
            tesseract.setPageSegMode(1);   // Automatic page segmentation with OSD

            String text = tesseract.doOCR(pdfFile);
            log.info("OCR extracted {} characters", text.length());
            return text;
        } catch (Exception e) {
            log.error("OCR extraction failed", e);
            return null;
        }
    }

    /**
     * Extract DIN (Document Identification Number)
     */
    private void extractDIN(Notice notice, String text) {
        Matcher matcher = DIN_PATTERN.matcher(text);
        if (matcher.find()) {
            notice.setDin(matcher.group(1).trim());
            log.debug("Extracted DIN: {}", notice.getDin());
        }
    }

    /**
     * Extract notice number
     */
    private void extractNoticeNumber(Notice notice, String text) {
        Matcher matcher = NOTICE_NUMBER_PATTERN.matcher(text);
        if (matcher.find()) {
            notice.setNoticeNumber(matcher.group(1).trim());
            log.debug("Extracted Notice Number: {}", notice.getNoticeNumber());
        }
    }

    /**
     * Extract assessment year
     */
    private void extractAssessmentYear(Notice notice, String text) {
        Matcher matcher = ASSESSMENT_YEAR_PATTERN.matcher(text);
        if (matcher.find()) {
            notice.setAssessmentYear(matcher.group(1).trim());
            log.debug("Extracted Assessment Year: {}", notice.getAssessmentYear());
        }
    }

    /**
     * Extract section number
     */
    private void extractSection(Notice notice, String text) {
        Matcher matcher = SECTION_PATTERN.matcher(text);
        if (matcher.find()) {
            notice.setSection(matcher.group(1).trim());
            log.debug("Extracted Section: {}", notice.getSection());
        }
    }

    /**
     * Extract dates (notice date and due date)
     */
    private void extractDates(Notice notice, String text) {
        // Extract due date
        Matcher dueMatcher = DUE_DATE_PATTERN.matcher(text);
        if (dueMatcher.find()) {
            LocalDate dueDate = parseDate(dueMatcher.group(1));
            if (dueDate != null) {
                notice.setDueDate(dueDate);
                log.debug("Extracted Due Date: {}", dueDate);
            }
        }

        // Extract notice date (first date found)
        Matcher dateMatcher = DATE_PATTERN.matcher(text);
        if (dateMatcher.find()) {
            LocalDate noticeDate = parseDate(dateMatcher.group(1));
            if (noticeDate != null && noticeDate.isBefore(LocalDate.now().plusDays(1))) {
                notice.setNoticeDate(noticeDate);
                log.debug("Extracted Notice Date: {}", noticeDate);
            }
        }
    }

    /**
     * Parse date string to LocalDate
     */
    private LocalDate parseDate(String dateStr) {
        if (dateStr == null) return null;

        DateTimeFormatter[] formatters = {
                DateTimeFormatter.ofPattern("dd-MM-yyyy"),
                DateTimeFormatter.ofPattern("dd/MM/yyyy"),
                DateTimeFormatter.ofPattern("dd-MM-yy"),
                DateTimeFormatter.ofPattern("dd/MM/yy")
        };

        for (DateTimeFormatter formatter : formatters) {
            try {
                return LocalDate.parse(dateStr, formatter);
            } catch (DateTimeParseException ignored) {
            }
        }

        log.warn("Could not parse date: {}", dateStr);
        return null;
    }

    /**
     * Extract financial amounts
     */
    private void extractAmounts(Notice notice, String text) {
        // Extract demand amount
        Matcher demandMatcher = DEMAND_PATTERN.matcher(text);
        if (demandMatcher.find()) {
            BigDecimal amount = parseAmount(demandMatcher.group(1));
            if (amount != null) {
                notice.setDemandAmount(amount);
                log.debug("Extracted Demand Amount: {}", amount);
            }
        }

        // Extract penalty
        Matcher penaltyMatcher = PENALTY_PATTERN.matcher(text);
        if (penaltyMatcher.find()) {
            BigDecimal amount = parseAmount(penaltyMatcher.group(1));
            if (amount != null) {
                notice.setPenaltyAmount(amount);
                log.debug("Extracted Penalty Amount: {}", amount);
            }
        }

        // Extract interest
        Matcher interestMatcher = INTEREST_PATTERN.matcher(text);
        if (interestMatcher.find()) {
            BigDecimal amount = parseAmount(interestMatcher.group(1));
            if (amount != null) {
                notice.setInterestAmount(amount);
                log.debug("Extracted Interest Amount: {}", amount);
            }
        }

        // Calculate total
        BigDecimal total = BigDecimal.ZERO;
        if (notice.getDemandAmount() != null) total = total.add(notice.getDemandAmount());
        if (notice.getPenaltyAmount() != null) total = total.add(notice.getPenaltyAmount());
        if (notice.getInterestAmount() != null) total = total.add(notice.getInterestAmount());

        if (total.compareTo(BigDecimal.ZERO) > 0) {
            notice.setTotalAmount(total);
        }
    }

    /**
     * Parse amount string to BigDecimal
     */
    private BigDecimal parseAmount(String amountStr) {
        if (amountStr == null) return null;

        try {
            String cleaned = amountStr.replaceAll(",", "");
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            log.warn("Could not parse amount: {}", amountStr);
            return null;
        }
    }

    /**
     * Extract subject/title of notice
     */
    private void extractSubject(Notice notice, String text) {
        // Look for common subject line patterns
        String[] subjectMarkers = {"Subject:", "Sub:", "RE:"};
        
        for (String marker : subjectMarkers) {
            int index = text.indexOf(marker);
            if (index != -1) {
                int endIndex = text.indexOf("\n", index + marker.length());
                if (endIndex == -1) endIndex = Math.min(index + marker.length() + 200, text.length());
                
                String subject = text.substring(index + marker.length(), endIndex).trim();
                notice.setSubject(subject);
                log.debug("Extracted Subject: {}", subject);
                return;
            }
        }

        // Fallback: use first 200 characters as subject
        if (text.length() > 200) {
            notice.setSubject(text.substring(0, 200).trim() + "...");
        } else {
            notice.setSubject(text.trim());
        }
    }

    /**
     * Calculate confidence score based on extracted fields
     */
    private double calculateConfidenceScore(Notice notice) {
        int score = 0;
        int maxScore = 0;

        // DIN (most important)
        maxScore += 30;
        if (notice.getDin() != null && !notice.getDin().isEmpty()) score += 30;

        // Section
        maxScore += 25;
        if (notice.getSection() != null && !notice.getSection().isEmpty()) score += 25;

        // Assessment Year
        maxScore += 15;
        if (notice.getAssessmentYear() != null) score += 15;

        // Notice Date
        maxScore += 10;
        if (notice.getNoticeDate() != null) score += 10;

        // Due Date
        maxScore += 10;
        if (notice.getDueDate() != null) score += 10;

        // Notice Number
        maxScore += 10;
        if (notice.getNoticeNumber() != null) score += 10;

        return (double) score / maxScore;
    }
}

