package com.tax.rakshak.form16;

import com.tax.rakshak.document.Document;
import com.tax.rakshak.exception.BusinessException;
import com.tax.rakshak.exception.ResourceNotFoundException;
import com.tax.rakshak.service.FileStorageService;
import com.tax.rakshak.user.User;
import com.tax.rakshak.user.UserRepository;
import java.lang.reflect.Field;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import technology.tabula.*;
import technology.tabula.extractors.SpreadsheetExtractionAlgorithm;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Implementation of Form16 parsing service
 * Uses PDFBox, Tabula, and Tesseract OCR
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class Form16ParsingServiceImpl implements Form16ParsingService {

    private final Form16DataRepository form16DataRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    @Value("${tesseract.data.path:}")
    private String tesseractDataPath;

    @Value("${form16.parsing.confidence.threshold:0.7}")
    private double confidenceThreshold;

    @Override
    @Transactional
    public Form16Data parseForm16(Document document, String username) throws Exception {
        log.info("Starting Form16 parsing for document ID: {}", document.getId());

        // Get user
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        // Check if already parsed
        if (form16DataRepository.existsByDocument(document)) {
            throw new BusinessException("Form16 already parsed for this document", "ALREADY_PARSED");
        }

        // Initialize parsing logs
        StringBuilder parsingLogs = new StringBuilder();
        StringBuilder parsingErrors = new StringBuilder();
        StringBuilder parsingWarnings = new StringBuilder();
        int fieldsExtracted = 0;
        int fieldsFailed = 0;

        parsingLogs.append(String.format("[%s] Starting Form16 parsing\n", LocalDateTime.now()));

        try {
            // Retrieve file
            byte[] fileBytes = fileStorageService.retrieveFile(
                    document.getStoredFilename(),
                    document.getEncrypted()
            );

            File tempFile = createTempFile(fileBytes);
            parsingLogs.append(String.format("[%s] Temp file created: %s\n", 
                    LocalDateTime.now(), tempFile.getAbsolutePath()));

            // Try PDFBox text extraction first
            String extractedText = "";
            String parsingMethod = "PDFBOX";
            
            try (PDDocument pdDocument = Loader.loadPDF(tempFile)) {
                PDFTextStripper stripper = new PDFTextStripper();
                extractedText = stripper.getText(pdDocument);
                
                parsingLogs.append(String.format("[%s] PDFBox extraction: %d characters\n",
                        LocalDateTime.now(), extractedText.length()));

                // Check if text layer exists
                if (extractedText.trim().length() < 100) {
                    parsingWarnings.append("Insufficient text extracted via PDFBox. Attempting OCR.\n");
                    parsingMethod = "OCR";
                    extractedText = performOCR(pdDocument, parsingLogs);
                }
            }

            // Extract tables using Tabula
            List<Table> tables = extractTables(tempFile, parsingLogs);
            parsingLogs.append(String.format("[%s] Tabula extracted %d tables\n",
                    LocalDateTime.now(), tables.size()));

            // Parse Form16 data
            Form16Data form16Data = Form16Data.builder()
                    .user(user)
                    .document(document)
                    .parsingStatus("PENDING")
                    .parsingMethod(parsingMethod)
                    .parsedAt(LocalDateTime.now())
                    .build();

            // Extract Part A - Deductor & Employee Details
            extractPartADetails(form16Data, extractedText, tables, parsingLogs, parsingErrors);
            
            // Extract Part B - Salary Details
            extractPartBSalaryDetails(form16Data, extractedText, tables, parsingLogs, parsingErrors);
            
            // Extract Exemptions under Section 10
            extractSection10Exemptions(form16Data, extractedText, tables, parsingLogs, parsingErrors);
            
            // Extract Deductions under Chapter VI-A
            extractChapterVIADeductions(form16Data, extractedText, tables, parsingLogs, parsingErrors);
            
            // Extract Tax Computation
            extractTaxComputation(form16Data, extractedText, tables, parsingLogs, parsingErrors);
            
            // Extract TDS Details
            extractTDSDetails(form16Data, extractedText, tables, parsingLogs, parsingErrors);

            // Calculate confidence score and field counts
            fieldsExtracted = countExtractedFields(form16Data);
            fieldsFailed = countExpectedFields() - fieldsExtracted;
            double confidenceScore = (double) fieldsExtracted / countExpectedFields();

            form16Data.setConfidenceScore(BigDecimal.valueOf(confidenceScore));
            form16Data.setFieldsExtracted(fieldsExtracted);
            form16Data.setFieldsFailed(fieldsFailed);

            // Determine parsing status
            if (confidenceScore >= 0.9) {
                form16Data.setParsingStatus("SUCCESS");
            } else if (confidenceScore >= confidenceThreshold) {
                form16Data.setParsingStatus("PARTIAL");
                parsingWarnings.append(String.format(
                        "Partial parsing: %.0f%% fields extracted\n", confidenceScore * 100));
            } else {
                form16Data.setParsingStatus("FAILED");
                parsingErrors.append(String.format(
                        "Low confidence: %.0f%% < %.0f%% threshold\n", 
                        confidenceScore * 100, confidenceThreshold * 100));
            }

            parsingLogs.append(String.format("[%s] Parsing complete: %s (%.0f%% confidence, %d/%d fields)\n",
                    LocalDateTime.now(), form16Data.getParsingStatus(), 
                    confidenceScore * 100, fieldsExtracted, countExpectedFields()));

            // Save logs
            form16Data.setParsingLogs(parsingLogs.toString());
            form16Data.setParsingErrors(parsingErrors.toString());
            form16Data.setParsingWarnings(parsingWarnings.toString());

            // Save to database
            Form16Data saved = form16DataRepository.save(form16Data);

            // Clean up temp file
            tempFile.delete();

            log.info("Form16 parsing completed. ID: {}, Status: {}, Confidence: {}%",
                    saved.getId(), saved.getParsingStatus(), String.format("%.0f", confidenceScore * 100));

            return saved;

        } catch (Exception e) {
            log.error("Form16 parsing failed: {}", e.getMessage(), e);
            parsingErrors.append(String.format("FATAL ERROR: %s\n", e.getMessage()));
            
            // Save failed parsing attempt
            Form16Data failedData = Form16Data.builder()
                    .user(user)
                    .document(document)
                    .parsingStatus("FAILED")
                    .parsingMethod("ERROR")
                    .parsingLogs(parsingLogs.toString())
                    .parsingErrors(parsingErrors.toString())
                    .parsingWarnings(parsingWarnings.toString())
                    .fieldsExtracted(0)
                    .fieldsFailed(countExpectedFields())
                    .confidenceScore(BigDecimal.ZERO)
                    .parsedAt(LocalDateTime.now())
                    .build();
            
            form16DataRepository.save(failedData);
            throw e;
        }
    }

    @Override
    @Transactional
    public Form16Data reparseForm16(Long form16Id, String username) throws Exception {
        Form16Data existingData = form16DataRepository.findById(form16Id)
                .orElseThrow(() -> new ResourceNotFoundException("Form16Data", "id", form16Id));

        // Delete existing data
        form16DataRepository.delete(existingData);

        // Re-parse
        return parseForm16(existingData.getDocument(), username);
    }

    @Override
    @Transactional
    public Form16Data verifyForm16Data(Long form16Id, String username) throws Exception {
        Form16Data form16Data = form16DataRepository.findById(form16Id)
                .orElseThrow(() -> new ResourceNotFoundException("Form16Data", "id", form16Id));

        form16Data.setIsVerified(true);
        return form16DataRepository.save(form16Data);
    }

    /**
     * Extract Part A details (Deductor and Employee)
     */
    private void extractPartADetails(Form16Data form16Data, String text, List<Table> tables,
                                     StringBuilder logs, StringBuilder errors) {
        logs.append(String.format("[%s] Extracting Part A details\n", LocalDateTime.now()));

        try {
            // Extract TAN
            Pattern tanPattern = Pattern.compile("TAN\\s*:?\\s*([A-Z]{4}[0-9]{5}[A-Z])", Pattern.CASE_INSENSITIVE);
            Matcher tanMatcher = tanPattern.matcher(text);
            if (tanMatcher.find()) {
                form16Data.setEmployerTan(tanMatcher.group(1).toUpperCase());
                logs.append("✓ Employer TAN extracted\n");
            } else {
                errors.append("✗ Employer TAN not found\n");
            }

            // Extract PAN
            Pattern panPattern = Pattern.compile("(?:PAN|Permanent Account Number)[^A-Z]*([A-Z]{5}[0-9]{4}[A-Z])", 
                    Pattern.CASE_INSENSITIVE);
            Matcher panMatcher = panPattern.matcher(text);
            int panCount = 0;
            while (panMatcher.find()) {
                String pan = panMatcher.group(1).toUpperCase();
                if (panCount == 0) {
                    form16Data.setEmployerPan(pan);
                    logs.append("✓ Employer PAN extracted\n");
                } else if (panCount == 1) {
                    form16Data.setEmployeePan(pan);
                    logs.append("✓ Employee PAN extracted\n");
                }
                panCount++;
            }

            // Extract Assessment Year
            Pattern ayPattern = Pattern.compile("Assessment Year[:\\s]*([0-9]{4}[-\\s]*[0-9]{4})", 
                    Pattern.CASE_INSENSITIVE);
            Matcher ayMatcher = ayPattern.matcher(text);
            if (ayMatcher.find()) {
                form16Data.setAssessmentYear(ayMatcher.group(1).replaceAll("\\s", "-"));
                logs.append("✓ Assessment Year extracted\n");
            }

            // Extract Employee Name (usually after "Name of the Employee")
            Pattern namePattern = Pattern.compile("Name of the Employee[:\\s]*([A-Za-z\\s]+)", 
                    Pattern.CASE_INSENSITIVE);
            Matcher nameMatcher = namePattern.matcher(text);
            if (nameMatcher.find()) {
                form16Data.setEmployeeName(nameMatcher.group(1).trim());
                logs.append("✓ Employee Name extracted\n");
            }

        } catch (Exception e) {
            errors.append(String.format("Error in Part A extraction: %s\n", e.getMessage()));
            log.error("Part A extraction error", e);
        }
    }

    /**
     * Extract Part B Salary details
     */
    private void extractPartBSalaryDetails(Form16Data form16Data, String text, List<Table> tables,
                                           StringBuilder logs, StringBuilder errors) {
        logs.append(String.format("[%s] Extracting Part B Salary details\n", LocalDateTime.now()));

        try {
            // Extract Gross Salary
            form16Data.setGrossSalary(extractAmount(text, "Gross Salary|Total\\s*\\(1\\+2\\+3\\)"));
            
            // Extract Standard Deduction
            form16Data.setStandardDeduction(extractAmount(text, "Standard Deduction|Less.*Deduction.*50000"));

            // Extract Professional Tax
            form16Data.setProfessionalTax(extractAmount(text, "Professional Tax|Entertainment allowance"));

            logs.append("✓ Salary details extracted\n");

        } catch (Exception e) {
            errors.append(String.format("Error in Part B Salary extraction: %s\n", e.getMessage()));
            log.error("Part B Salary extraction error", e);
        }
    }

    /**
     * Extract Section 10 Exemptions
     */
    private void extractSection10Exemptions(Form16Data form16Data, String text, List<Table> tables,
                                            StringBuilder logs, StringBuilder errors) {
        logs.append(String.format("[%s] Extracting Section 10 Exemptions\n", LocalDateTime.now()));

        try {
            // Extract HRA Exemption
            form16Data.setExemption10Hra(extractAmount(text, "House Rent Allowance|HRA.*10\\(13A\\)"));
            
            // Extract LTA Exemption
            form16Data.setExemption10Lta(extractAmount(text, "Leave Travel Allowance|LTA"));

            // Calculate total
            BigDecimal totalExemptions = BigDecimal.ZERO;
            if (form16Data.getExemption10Hra() != null) totalExemptions = totalExemptions.add(form16Data.getExemption10Hra());
            if (form16Data.getExemption10Lta() != null) totalExemptions = totalExemptions.add(form16Data.getExemption10Lta());
            form16Data.setTotalExemptions10(totalExemptions);

            logs.append("✓ Section 10 Exemptions extracted\n");

        } catch (Exception e) {
            errors.append(String.format("Error in Section 10 extraction: %s\n", e.getMessage()));
            log.error("Section 10 extraction error", e);
        }
    }

    /**
     * Extract Chapter VI-A Deductions with breakdown
     */
    private void extractChapterVIADeductions(Form16Data form16Data, String text, List<Table> tables,
                                             StringBuilder logs, StringBuilder errors) {
        logs.append(String.format("[%s] Extracting Chapter VI-A Deductions\n", LocalDateTime.now()));

        try {
            // Extract all deductions
            form16Data.setDeduction80c(extractAmount(text, "80C|Section 80C"));
            form16Data.setDeduction80ccc(extractAmount(text, "80CCC|Section 80CCC"));
            form16Data.setDeduction80ccd1(extractAmount(text, "80CCD\\(1\\)|Section 80CCD\\(1\\)"));
            form16Data.setDeduction80ccd1b(extractAmount(text, "80CCD\\(1B\\)|Section 80CCD\\(1B\\)"));
            form16Data.setDeduction80ccd2(extractAmount(text, "80CCD\\(2\\)|Section 80CCD\\(2\\)"));
            form16Data.setDeduction80d(extractAmount(text, "80D|Section 80D"));
            form16Data.setDeduction80dd(extractAmount(text, "80DD|Section 80DD"));
            form16Data.setDeduction80ddb(extractAmount(text, "80DDB|Section 80DDB"));
            form16Data.setDeduction80e(extractAmount(text, "80E|Section 80E"));
            form16Data.setDeduction80ee(extractAmount(text, "80EE|Section 80EE"));
            form16Data.setDeduction80eea(extractAmount(text, "80EEA|Section 80EEA"));
            form16Data.setDeduction80eeb(extractAmount(text, "80EEB|Section 80EEB"));
            form16Data.setDeduction80g(extractAmount(text, "80G|Section 80G"));
            form16Data.setDeduction80gg(extractAmount(text, "80GG|Section 80GG"));
            form16Data.setDeduction80gga(extractAmount(text, "80GGA|Section 80GGA"));
            form16Data.setDeduction80ggc(extractAmount(text, "80GGC|Section 80GGC"));
            form16Data.setDeduction80ttb(extractAmount(text, "80TTB|Section 80TTB"));
            form16Data.setDeduction80u(extractAmount(text, "80U|Section 80U"));

            // Calculate total
            BigDecimal totalDeductions = BigDecimal.ZERO;
            totalDeductions = addIfNotNull(totalDeductions, form16Data.getDeduction80c());
            totalDeductions = addIfNotNull(totalDeductions, form16Data.getDeduction80ccc());
            totalDeductions = addIfNotNull(totalDeductions, form16Data.getDeduction80ccd1());
            totalDeductions = addIfNotNull(totalDeductions, form16Data.getDeduction80ccd1b());
            totalDeductions = addIfNotNull(totalDeductions, form16Data.getDeduction80ccd2());
            totalDeductions = addIfNotNull(totalDeductions, form16Data.getDeduction80d());
            totalDeductions = addIfNotNull(totalDeductions, form16Data.getDeduction80dd());
            totalDeductions = addIfNotNull(totalDeductions, form16Data.getDeduction80ddb());
            totalDeductions = addIfNotNull(totalDeductions, form16Data.getDeduction80e());
            totalDeductions = addIfNotNull(totalDeductions, form16Data.getDeduction80g());
            totalDeductions = addIfNotNull(totalDeductions, form16Data.getDeduction80gg());
            totalDeductions = addIfNotNull(totalDeductions, form16Data.getDeduction80u());
            
            form16Data.setTotalDeductionsChapterVia(totalDeductions);

            logs.append("✓ Chapter VI-A Deductions extracted\n");

        } catch (Exception e) {
            errors.append(String.format("Error in Chapter VI-A extraction: %s\n", e.getMessage()));
            log.error("Chapter VI-A extraction error", e);
        }
    }

    /**
     * Extract Tax Computation details
     */
    private void extractTaxComputation(Form16Data form16Data, String text, List<Table> tables,
                                       StringBuilder logs, StringBuilder errors) {
        logs.append(String.format("[%s] Extracting Tax Computation\n", LocalDateTime.now()));

        try {
            // Extract taxable salary
            form16Data.setTaxableSalary(extractAmount(text, "Taxable Salary|Income chargeable under"));
            
            // Extract tax on total income
            form16Data.setTaxOnTotalIncome(extractAmount(text, "Tax on total income|Income-tax"));
            
            // Extract surcharge
            form16Data.setSurcharge(extractAmount(text, "Surcharge|Add.*Surcharge"));
            
            // Extract cess
            form16Data.setHealthEducationCess(extractAmount(text, "Health and Education Cess|Cess"));

            logs.append("✓ Tax Computation extracted\n");

        } catch (Exception e) {
            errors.append(String.format("Error in Tax Computation extraction: %s\n", e.getMessage()));
            log.error("Tax Computation extraction error", e);
        }
    }

    /**
     * Extract TDS Details
     */
    private void extractTDSDetails(Form16Data form16Data, String text, List<Table> tables,
                                   StringBuilder logs, StringBuilder errors) {
        logs.append(String.format("[%s] Extracting TDS Details\n", LocalDateTime.now()));

        try {
            // Extract total TDS
            form16Data.setTdsDeductedYearly(extractAmount(text, "Total Tax Deducted|TDS.*deducted"));

            // Try to extract quarterly TDS
            Pattern quarterPattern = Pattern.compile("Quarter\\s*([1-4])[^0-9]*([0-9,]+\\.?[0-9]*)");
            Matcher quarterMatcher = quarterPattern.matcher(text);
            while (quarterMatcher.find()) {
                int quarter = Integer.parseInt(quarterMatcher.group(1));
                BigDecimal amount = parseAmount(quarterMatcher.group(2));
                switch (quarter) {
                    case 1: form16Data.setTdsQuarter1(amount); break;
                    case 2: form16Data.setTdsQuarter2(amount); break;
                    case 3: form16Data.setTdsQuarter3(amount); break;
                    case 4: form16Data.setTdsQuarter4(amount); break;
                }
            }

            logs.append("✓ TDS Details extracted\n");

        } catch (Exception e) {
            errors.append(String.format("Error in TDS extraction: %s\n", e.getMessage()));
            log.error("TDS extraction error", e);
        }
    }

    /**
     * Extract amount from text using pattern
     */
    private BigDecimal extractAmount(String text, String pattern) {
        try {
            Pattern p = Pattern.compile(pattern + "[^0-9]*([0-9,]+\\.?[0-9]*)", Pattern.CASE_INSENSITIVE);
            Matcher m = p.matcher(text);
            if (m.find()) {
                return parseAmount(m.group(1));
            }
        } catch (Exception e) {
            log.debug("Failed to extract amount for pattern: {}", pattern);
        }
        return null;
    }

    /**
     * Parse amount string to BigDecimal
     */
    private BigDecimal parseAmount(String amountStr) {
        if (amountStr == null || amountStr.trim().isEmpty()) {
            return null;
        }
        String cleaned = amountStr.replaceAll("[,\\s]", "");
        try {
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Add BigDecimal if not null
     */
    private BigDecimal addIfNotNull(BigDecimal total, BigDecimal value) {
        return value != null ? total.add(value) : total;
    }

    /**
     * Extract tables using Tabula
     */
    private List<Table> extractTables(File pdfFile, StringBuilder logs) {
        List<Table> allTables = new ArrayList<>();
        PDDocument document = null;
        ObjectExtractor extractor = null;
        try {
            document = Loader.loadPDF(pdfFile);
            extractor = new ObjectExtractor(document);
            SpreadsheetExtractionAlgorithm sea = new SpreadsheetExtractionAlgorithm();
            PageIterator pages = extractor.extract();
            
            while (pages.hasNext()) {
                Page page = pages.next();
                List<Table> tables = sea.extract(page);
                allTables.addAll(tables);
            }
            logs.append(String.format("Tabula extracted %d tables\n", allTables.size()));
        } catch (Exception e) {
            logs.append(String.format("Tabula extraction failed: %s\n", e.getMessage()));
            log.warn("Tabula extraction failed", e);
        } finally {
            if (extractor != null) {
                try {
                    extractor.close();
                } catch (IOException e) {
                    log.warn("Failed to close ObjectExtractor", e);
                }
            }
            if (document != null) {
                try {
                    document.close();
                } catch (IOException e) {
                    log.warn("Failed to close PDDocument", e);
                }
            }
        }
        return allTables;
    }

    /**
     * Perform OCR using Tesseract
     */
    private String performOCR(PDDocument pdDocument, StringBuilder logs) {
        StringBuilder ocrText = new StringBuilder();
        try {
            Tesseract tesseract = new Tesseract();
            if (tesseractDataPath != null && !tesseractDataPath.isEmpty()) {
                tesseract.setDatapath(tesseractDataPath);
            }
            tesseract.setLanguage("eng");

            PDFRenderer renderer = new PDFRenderer(pdDocument);
            for (int page = 0; page < pdDocument.getNumberOfPages(); page++) {
                BufferedImage image = renderer.renderImageWithDPI(page, 300);
                String pageText = tesseract.doOCR(image);
                ocrText.append(pageText).append("\n");
                logs.append(String.format("OCR page %d: %d characters\n", page + 1, pageText.length()));
            }
        } catch (TesseractException | IOException e) {
            logs.append(String.format("OCR failed: %s\n", e.getMessage()));
            log.error("OCR failed", e);
        }
        return ocrText.toString();
    }

    /**
     * Create temporary file
     */
    private File createTempFile(byte[] fileBytes) throws IOException {
        File tempFile = File.createTempFile("form16_", ".pdf");
        java.nio.file.Files.write(tempFile.toPath(), fileBytes);
        return tempFile;
    }

    /**
     * Count extracted fields
     */
    private int countExtractedFields(Form16Data data) {
        int count = 0;
        if (data.getEmployerTan() != null) count++;
        if (data.getEmployerPan() != null) count++;
        if (data.getEmployeePan() != null) count++;
        if (data.getEmployeeName() != null) count++;
        if (data.getAssessmentYear() != null) count++;
        if (data.getGrossSalary() != null) count++;
        if (data.getDeduction80c() != null) count++;
        if (data.getDeduction80d() != null) count++;
        if (data.getTaxableSalary() != null) count++;
        if (data.getTdsDeductedYearly() != null) count++;
        if (data.getTaxOnTotalIncome() != null) count++;
        if (data.getSurcharge() != null) count++;
        if (data.getHealthEducationCess() != null) count++;
        // Add more field checks as needed
        return count;
    }

    /**
     * Get expected field count
     */
    private int countExpectedFields() {
        int count = 0;
        for (Field field : Form16Data.class.getDeclaredFields()) {
            if (field.getType().equals(String.class) || field.getType().equals(BigDecimal.class)) {
                count++;
            }
        }
        return count;
    }
}
