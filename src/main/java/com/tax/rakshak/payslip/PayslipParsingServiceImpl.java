package com.tax.rakshak.payslip;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tax.rakshak.document.Document;
import com.tax.rakshak.exception.ResourceNotFoundException;
import com.tax.rakshak.service.FileStorageService;
import com.tax.rakshak.user.User;
import com.tax.rakshak.user.UserRepository;
import java.lang.reflect.Field;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.PDFTextStripperByArea;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Implementation of Payslip parsing service with layout-aware extraction
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PayslipParsingServiceImpl implements PayslipParsingService {

    private final MonthlySalarySlipRepository salarySlipRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final ObjectMapper objectMapper;

    @Value("${tesseract.data.path:}")
    private String tesseractDataPath;

    @Value("${payslip.parsing.confidence.threshold:0.7}")
    private double confidenceThreshold;

    @Override
    @Transactional
    public List<MonthlySalarySlip> parsePayslip(Document document, String username) throws Exception {
        log.info("Starting Payslip parsing for document ID: {}", document.getId());

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        StringBuilder parsingLogs = new StringBuilder();
        StringBuilder parsingErrors = new StringBuilder();
        StringBuilder parsingWarnings = new StringBuilder();

        parsingLogs.append(String.format("[%s] Starting Payslip parsing\n", LocalDateTime.now()));

        List<MonthlySalarySlip> parsedSlips = new ArrayList<>();

        try {
            // Retrieve file
            byte[] fileBytes = fileStorageService.retrieveFile(
                    document.getStoredFilename(),
                    document.getEncrypted()
            );

            File tempFile = createTempFile(fileBytes);
            parsingLogs.append(String.format("[%s] Temp file created: %s\n",
                    LocalDateTime.now(), tempFile.getAbsolutePath()));

            // Extract text using PDFBox
            String extractedText = "";
            PDDocument pdDocument = Loader.loadPDF(tempFile);
            
            try {
                PDFTextStripper stripper = new PDFTextStripper();
                extractedText = stripper.getText(pdDocument);
                parsingLogs.append(String.format("[%s] PDFBox extraction: %d characters\n",
                        LocalDateTime.now(), extractedText.length()));

                // Detect template/format
                PayslipTemplate template = detectTemplate(extractedText);
                parsingLogs.append(String.format("[%s] Detected template: %s\n",
                        LocalDateTime.now(), template.getDisplayName()));

                // Parse using hybrid approach (coordinates + regex)
                MonthlySalarySlip salarySlip = parseUsingHybridApproach(
                        pdDocument, extractedText, template, user, document,
                        parsingLogs, parsingErrors, parsingWarnings
                );

                parsedSlips.add(salarySlip);

            } finally {
                pdDocument.close();
            }

            // Save to database
            List<MonthlySalarySlip> savedSlips = salarySlipRepository.saveAll(parsedSlips);

            // Clean up temp file
            tempFile.delete();

            log.info("Payslip parsing completed. {} slips extracted", savedSlips.size());
            return savedSlips;

        } catch (Exception e) {
            log.error("Payslip parsing failed: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    @Transactional
    public MonthlySalarySlip reparsePayslip(Long salarySlipId, String username) throws Exception {
        MonthlySalarySlip existingSlip = salarySlipRepository.findById(salarySlipId)
                .orElseThrow(() -> new ResourceNotFoundException("MonthlySalarySlip", "id", salarySlipId));

        salarySlipRepository.delete(existingSlip);

        List<MonthlySalarySlip> reparsed = parsePayslip(existingSlip.getDocument(), username);
        return reparsed.isEmpty() ? null : reparsed.get(0);
    }

    @Override
    @Transactional
    public MonthlySalarySlip verifyPayslipData(Long salarySlipId, String username) throws Exception {
        MonthlySalarySlip salarySlip = salarySlipRepository.findById(salarySlipId)
                .orElseThrow(() -> new ResourceNotFoundException("MonthlySalarySlip", "id", salarySlipId));

        salarySlip.setIsVerified(true);
        return salarySlipRepository.save(salarySlip);
    }

    @Override
    public PayslipTemplate detectTemplate(String pdfText) {
        String textLower = pdfText.toLowerCase();

        // Check for company-specific keywords
        if (textLower.contains("tata consultancy") || textLower.contains("tcs limited")) {
            return PayslipTemplate.TCS;
        } else if (textLower.contains("infosys limited") || textLower.contains("infosys technologies")) {
            return PayslipTemplate.INFOSYS;
        } else if (textLower.contains("wipro limited") || textLower.contains("wipro technologies")) {
            return PayslipTemplate.WIPRO;
        } else if (textLower.contains("hcl technologies") || textLower.contains("hcl tech")) {
            return PayslipTemplate.HCL;
        } else if (textLower.contains("tech mahindra")) {
            return PayslipTemplate.TECH_MAHINDRA;
        } else if (textLower.contains("cognizant technology") || textLower.contains("cognizant india")) {
            return PayslipTemplate.COGNIZANT;
        } else if (textLower.contains("google india") || textLower.contains("google llc")) {
            return PayslipTemplate.GOOGLE_INDIA;
        } else if (textLower.contains("microsoft india") || textLower.contains("microsoft corporation india")) {
            return PayslipTemplate.MICROSOFT_INDIA;
        } else if (textLower.contains("amazon india") || textLower.contains("amazon development centre")) {
            return PayslipTemplate.AMAZON_INDIA;
        } else if (textLower.contains("meta platforms") || textLower.contains("facebook india")) {
            return PayslipTemplate.META_INDIA;
        } else if (textLower.contains("apple india")) {
            return PayslipTemplate.APPLE_INDIA;
        } else if (textLower.contains("accenture")) {
            return PayslipTemplate.ACCENTURE;
        } else if (textLower.contains("ibm india")) {
            return PayslipTemplate.IBM_INDIA;
        } else if (textLower.contains("oracle india")) {
            return PayslipTemplate.ORACLE_INDIA;
        } else if (textLower.contains("salesforce india")) {
            return PayslipTemplate.SALESFORCE_INDIA;
        } else if (textLower.contains("flipkart")) {
            return PayslipTemplate.FLIPKART;
        } else if (textLower.contains("paytm")) {
            return PayslipTemplate.PAYTM;
        } else if (textLower.contains("ola cabs") || textLower.contains("ola electric")) {
            return PayslipTemplate.OLA;
        } else if (textLower.contains("swiggy")) {
            return PayslipTemplate.SWIGGY;
        } else if (textLower.contains("zomato")) {
            return PayslipTemplate.ZOMATO;
        } else {
            return PayslipTemplate.STANDARD_INDIAN;
        }
    }

    /**
     * Parse using hybrid approach (coordinates + regex)
     */
    private MonthlySalarySlip parseUsingHybridApproach(
            PDDocument pdDocument, String extractedText, PayslipTemplate template,
            User user, Document document,
            StringBuilder logs, StringBuilder errors, StringBuilder warnings) throws Exception {

        logs.append(String.format("[%s] Using hybrid parsing approach\n", LocalDateTime.now()));

        // Initialize salary slip
        MonthlySalarySlip salarySlip = MonthlySalarySlip.builder()
                .user(user)
                .document(document)
                .companyTemplate(template)
                .parsingMethod("HYBRID")
                .parsingStatus("PENDING")
                .parsedAt(LocalDateTime.now())
                .build();

        // Track field-level confidence
        Map<String, Double> fieldConfidence = new HashMap<>();

        // Extract using coordinates (if available)
        PayslipCoordinates coordinates = PayslipCoordinates.getCoordinatesForTemplate(template);
        extractUsingCoordinates(pdDocument, coordinates, salarySlip, fieldConfidence, logs);

        // Extract using regex (fallback and validation)
        extractUsingRegex(extractedText, salarySlip, fieldConfidence, logs, errors);

        // Extract company details
        extractCompanyDetails(extractedText, salarySlip, fieldConfidence, logs);

        // Extract employee details
        extractEmployeeDetails(extractedText, salarySlip, fieldConfidence, logs);

        // Extract month/year
        extractMonthYear(extractedText, salarySlip, fieldConfidence, logs, errors);

        // Calculate totals and validate
        calculateTotalsAndValidate(salarySlip, fieldConfidence, logs, warnings);

        // Calculate overall confidence
        double overallConfidence = calculateOverallConfidence(fieldConfidence);
        salarySlip.setOverallConfidence(BigDecimal.valueOf(overallConfidence).setScale(2, RoundingMode.HALF_UP));

        // Count extracted fields
        int fieldsExtracted = countExtractedFields(salarySlip);
        int totalFields = countTotalFields();
        salarySlip.setFieldsExtracted(fieldsExtracted);
        salarySlip.setFieldsFailed(totalFields - fieldsExtracted);

        // Determine parsing status
        if (overallConfidence >= 0.9) {
            salarySlip.setParsingStatus("SUCCESS");
        } else if (overallConfidence >= confidenceThreshold) {
            salarySlip.setParsingStatus("PARTIAL");
            warnings.append(String.format("Partial parsing: %.0f%% confidence\n", overallConfidence * 100));
        } else {
            salarySlip.setParsingStatus("FAILED");
            errors.append(String.format("Low confidence: %.0f%% < %.0f%%\n",
                    overallConfidence * 100, confidenceThreshold * 100));
        }

        // Store field confidence as JSON
        try {
            salarySlip.setFieldConfidenceScores(objectMapper.writeValueAsString(fieldConfidence));
        } catch (Exception e) {
            log.warn("Failed to serialize field confidence scores", e);
        }

        // Store logs
        salarySlip.setParsingLogs(logs.toString());
        salarySlip.setParsingErrors(errors.toString());
        salarySlip.setParsingWarnings(warnings.toString());

        logs.append(String.format("[%s] Parsing complete: %s (%.0f%% confidence, %d/%d fields)\n",
                LocalDateTime.now(), salarySlip.getParsingStatus(),
                overallConfidence * 100, fieldsExtracted, totalFields));

        return salarySlip;
    }

    /**
     * Extract using PDF coordinates
     */
    private void extractUsingCoordinates(PDDocument pdDocument, PayslipCoordinates coordinates,
                                         MonthlySalarySlip salarySlip, Map<String, Double> fieldConfidence,
                                         StringBuilder logs) {
        try {
            logs.append(String.format("[%s] Extracting using coordinates for template: %s\n",
                    LocalDateTime.now(), coordinates.getTemplate().name()));

            PDPage page = pdDocument.getPage(coordinates.getPageNumber());
            PDFTextStripperByArea stripper = new PDFTextStripperByArea();
            stripper.setSortByPosition(true);

            // Add regions
            if (coordinates.getBasicSalaryRegion() != null) {
                stripper.addRegion("basic", coordinates.getBasicSalaryRegion());
            }
            if (coordinates.getHraRegion() != null) {
                stripper.addRegion("hra", coordinates.getHraRegion());
            }
            if (coordinates.getSpecialAllowanceRegion() != null) {
                stripper.addRegion("special", coordinates.getSpecialAllowanceRegion());
            }
            if (coordinates.getGrossEarningsRegion() != null) {
                stripper.addRegion("gross", coordinates.getGrossEarningsRegion());
            }
            if (coordinates.getPfRegion() != null) {
                stripper.addRegion("pf", coordinates.getPfRegion());
            }
            if (coordinates.getProfessionalTaxRegion() != null) {
                stripper.addRegion("pt", coordinates.getProfessionalTaxRegion());
            }
            if (coordinates.getTdsRegion() != null) {
                stripper.addRegion("tds", coordinates.getTdsRegion());
            }
            if (coordinates.getNetPayRegion() != null) {
                stripper.addRegion("netPay", coordinates.getNetPayRegion());
            }

            // Extract text from regions
            stripper.extractRegions(page);

            // Parse extracted values
            BigDecimal basic = parseAmountFromRegion(stripper.getTextForRegion("basic"));
            if (basic != null && salarySlip.getBasicSalary() == null) {
                salarySlip.setBasicSalary(basic);
                fieldConfidence.put("basicSalary", 0.95);
                logs.append("✓ Basic Salary extracted (coordinates)\n");
            }

            BigDecimal hra = parseAmountFromRegion(stripper.getTextForRegion("hra"));
            if (hra != null && salarySlip.getHra() == null) {
                salarySlip.setHra(hra);
                fieldConfidence.put("hra", 0.95);
                logs.append("✓ HRA extracted (coordinates)\n");
            }

            BigDecimal special = parseAmountFromRegion(stripper.getTextForRegion("special"));
            if (special != null && salarySlip.getSpecialAllowance() == null) {
                salarySlip.setSpecialAllowance(special);
                fieldConfidence.put("specialAllowance", 0.95);
                logs.append("✓ Special Allowance extracted (coordinates)\n");
            }

            BigDecimal gross = parseAmountFromRegion(stripper.getTextForRegion("gross"));
            if (gross != null && salarySlip.getGrossEarnings() == null) {
                salarySlip.setGrossEarnings(gross);
                fieldConfidence.put("grossEarnings", 0.95);
                logs.append("✓ Gross Earnings extracted (coordinates)\n");
            }

            BigDecimal pf = parseAmountFromRegion(stripper.getTextForRegion("pf"));
            if (pf != null && salarySlip.getEpfEmployee() == null) {
                salarySlip.setEpfEmployee(pf);
                fieldConfidence.put("epfEmployee", 0.95);
                logs.append("✓ EPF extracted (coordinates)\n");
            }

            BigDecimal pt = parseAmountFromRegion(stripper.getTextForRegion("pt"));
            if (pt != null && salarySlip.getProfessionalTax() == null) {
                salarySlip.setProfessionalTax(pt);
                fieldConfidence.put("professionalTax", 0.95);
                logs.append("✓ Professional Tax extracted (coordinates)\n");
            }

            BigDecimal tds = parseAmountFromRegion(stripper.getTextForRegion("tds"));
            if (tds != null && salarySlip.getTds() == null) {
                salarySlip.setTds(tds);
                fieldConfidence.put("tds", 0.95);
                logs.append("✓ TDS extracted (coordinates)\n");
            }

            BigDecimal netPay = parseAmountFromRegion(stripper.getTextForRegion("netPay"));
            if (netPay != null && salarySlip.getNetPay() == null) {
                salarySlip.setNetPay(netPay);
                fieldConfidence.put("netPay", 0.95);
                logs.append("✓ Net Pay extracted (coordinates)\n");
            }

        } catch (Exception e) {
            logs.append(String.format("Coordinate extraction error: %s\n", e.getMessage()));
            log.debug("Coordinate extraction failed", e);
        }
    }

    /**
     * Extract using regex patterns
     */
    private void extractUsingRegex(String text, MonthlySalarySlip salarySlip,
                                    Map<String, Double> fieldConfidence,
                                    StringBuilder logs, StringBuilder errors) {
        logs.append(String.format("[%s] Extracting using regex patterns\n", LocalDateTime.now()));

        // Extract Basic Salary
        if (salarySlip.getBasicSalary() == null) {
            BigDecimal basic = extractAmountWithPattern(text,
                    "Basic\\s*Salary|Basic\\s*Pay|BASIC", fieldConfidence, "basicSalary", 0.85);
            if (basic != null) {
                salarySlip.setBasicSalary(basic);
                logs.append("✓ Basic Salary extracted (regex)\n");
            }
        }

        // Extract HRA
        if (salarySlip.getHra() == null) {
            BigDecimal hra = extractAmountWithPattern(text,
                    "House\\s*Rent\\s*Allowance|HRA|H\\.R\\.A", fieldConfidence, "hra", 0.85);
            if (hra != null) {
                salarySlip.setHra(hra);
                logs.append("✓ HRA extracted (regex)\n");
            }
        }

        // Extract Special Allowance
        if (salarySlip.getSpecialAllowance() == null) {
            BigDecimal special = extractAmountWithPattern(text,
                    "Special\\s*Allowance|Variable\\s*Allowance", fieldConfidence, "specialAllowance", 0.85);
            if (special != null) {
                salarySlip.setSpecialAllowance(special);
                logs.append("✓ Special Allowance extracted (regex)\n");
            }
        }

        // Extract Conveyance Allowance
        BigDecimal conveyance = extractAmountWithPattern(text,
                "Conveyance\\s*Allowance|Transport\\s*Allowance", fieldConfidence, "conveyanceAllowance", 0.80);
        if (conveyance != null) {
            salarySlip.setConveyanceAllowance(conveyance);
            logs.append("✓ Conveyance Allowance extracted (regex)\n");
        }

        // Extract Medical Allowance
        BigDecimal medical = extractAmountWithPattern(text,
                "Medical\\s*Allowance|Medical\\s*Reimbursement", fieldConfidence, "medicalAllowance", 0.80);
        if (medical != null) {
            salarySlip.setMedicalAllowance(medical);
            logs.append("✓ Medical Allowance extracted (regex)\n");
        }

        // Extract LTA
        BigDecimal lta = extractAmountWithPattern(text,
                "Leave\\s*Travel\\s*Allowance|LTA|L\\.T\\.A", fieldConfidence, "lta", 0.80);
        if (lta != null) {
            salarySlip.setLta(lta);
            logs.append("✓ LTA extracted (regex)\n");
        }

        // Extract Bonus
        BigDecimal bonus = extractAmountWithPattern(text,
                "Bonus|Performance\\s*Bonus|Annual\\s*Bonus", fieldConfidence, "bonus", 0.75);
        if (bonus != null) {
            salarySlip.setBonus(bonus);
            logs.append("✓ Bonus extracted (regex)\n");
        }

        // Extract Gross Earnings
        if (salarySlip.getGrossEarnings() == null) {
            BigDecimal gross = extractAmountWithPattern(text,
                    "Gross\\s*Earnings|Gross\\s*Salary|Total\\s*Earnings", fieldConfidence, "grossEarnings", 0.90);
            if (gross != null) {
                salarySlip.setGrossEarnings(gross);
                logs.append("✓ Gross Earnings extracted (regex)\n");
            }
        }

        // Extract EPF Employee
        if (salarySlip.getEpfEmployee() == null) {
            BigDecimal pf = extractAmountWithPattern(text,
                    "Provident\\s*Fund|EPF|PF\\s*Employee|Employee\\s*PF", fieldConfidence, "epfEmployee", 0.85);
            if (pf != null) {
                salarySlip.setEpfEmployee(pf);
                logs.append("✓ EPF Employee extracted (regex)\n");
            }
        }

        // Extract EPF Employer
        BigDecimal pfEmployer = extractAmountWithPattern(text,
                "Employer\\s*PF|EPF\\s*Employer|PF\\s*Employer", fieldConfidence, "epfEmployer", 0.80);
        if (pfEmployer != null) {
            salarySlip.setEpfEmployer(pfEmployer);
            logs.append("✓ EPF Employer extracted (regex)\n");
        }

        // Extract Professional Tax
        if (salarySlip.getProfessionalTax() == null) {
            BigDecimal pt = extractAmountWithPattern(text,
                    "Professional\\s*Tax|Prof\\s*Tax|PT|P\\.Tax", fieldConfidence, "professionalTax", 0.85);
            if (pt != null) {
                salarySlip.setProfessionalTax(pt);
                logs.append("✓ Professional Tax extracted (regex)\n");
            }
        }

        // Extract TDS
        if (salarySlip.getTds() == null) {
            BigDecimal tds = extractAmountWithPattern(text,
                    "Tax\\s*Deducted\\s*at\\s*Source|TDS|Income\\s*Tax", fieldConfidence, "tds", 0.85);
            if (tds != null) {
                salarySlip.setTds(tds);
                logs.append("✓ TDS extracted (regex)\n");
            }
        }

        // Extract ESI
        BigDecimal esi = extractAmountWithPattern(text,
                "Employee\\s*State\\s*Insurance|ESI|E\\.S\\.I", fieldConfidence, "esi", 0.80);
        if (esi != null) {
            salarySlip.setEsi(esi);
            logs.append("✓ ESI extracted (regex)\n");
        }

        // Extract Total Deductions
        BigDecimal totalDeductions = extractAmountWithPattern(text,
                "Total\\s*Deductions|Total\\s*Deduction", fieldConfidence, "totalDeductions", 0.90);
        if (totalDeductions != null) {
            salarySlip.setTotalDeductions(totalDeductions);
            logs.append("✓ Total Deductions extracted (regex)\n");
        }

        // Extract Net Pay
        if (salarySlip.getNetPay() == null) {
            BigDecimal netPay = extractAmountWithPattern(text,
                    "Net\\s*Pay|Net\\s*Salary|Take\\s*Home|Net\\s*Amount", fieldConfidence, "netPay", 0.90);
            if (netPay != null) {
                salarySlip.setNetPay(netPay);
                logs.append("✓ Net Pay extracted (regex)\n");
            }
        }
    }

    /**
     * Extract company details
     */
    private void extractCompanyDetails(String text, MonthlySalarySlip salarySlip,
                                       Map<String, Double> fieldConfidence, StringBuilder logs) {
        // Company name is usually at the top
        Pattern companyPattern = Pattern.compile("^([A-Z][A-Za-z\\s&,.-]+(?:Limited|Ltd|Pvt|Private|Inc|Corporation))",
                Pattern.MULTILINE);
        Matcher matcher = companyPattern.matcher(text);
        if (matcher.find()) {
            salarySlip.setCompanyName(matcher.group(1).trim());
            fieldConfidence.put("companyName", 0.85);
            logs.append("✓ Company Name extracted\n");
        }
    }

    /**
     * Extract employee details
     */
    private void extractEmployeeDetails(String text, MonthlySalarySlip salarySlip,
                                        Map<String, Double> fieldConfidence, StringBuilder logs) {
        // Extract Employee ID
        Pattern empIdPattern = Pattern.compile("Employee\\s*(?:ID|Code|Number)[:\\s]*([A-Z0-9]+)", Pattern.CASE_INSENSITIVE);
        Matcher empIdMatcher = empIdPattern.matcher(text);
        if (empIdMatcher.find()) {
            salarySlip.setEmployeeId(empIdMatcher.group(1).trim());
            fieldConfidence.put("employeeId", 0.90);
            logs.append("✓ Employee ID extracted\n");
        }

        // Extract Employee Name
        Pattern empNamePattern = Pattern.compile("Employee\\s*Name[:\\s]*([A-Za-z\\s]+)", Pattern.CASE_INSENSITIVE);
        Matcher empNameMatcher = empNamePattern.matcher(text);
        if (empNameMatcher.find()) {
            salarySlip.setEmployeeName(empNameMatcher.group(1).trim());
            fieldConfidence.put("employeeName", 0.90);
            logs.append("✓ Employee Name extracted\n");
        }

        // Extract PAN
        Pattern panPattern = Pattern.compile("PAN[:\\s]*([A-Z]{5}[0-9]{4}[A-Z])", Pattern.CASE_INSENSITIVE);
        Matcher panMatcher = panPattern.matcher(text);
        if (panMatcher.find()) {
            salarySlip.setEmployeePan(panMatcher.group(1).toUpperCase());
            fieldConfidence.put("employeePan", 0.95);
            logs.append("✓ Employee PAN extracted\n");
        }

        // Extract Designation
        Pattern designationPattern = Pattern.compile("Designation[:\\s]*([A-Za-z\\s]+)", Pattern.CASE_INSENSITIVE);
        Matcher designationMatcher = designationPattern.matcher(text);
        if (designationMatcher.find()) {
            salarySlip.setDesignation(designationMatcher.group(1).trim());
            fieldConfidence.put("designation", 0.85);
            logs.append("✓ Designation extracted\n");
        }

        // Extract UAN
        Pattern uanPattern = Pattern.compile("UAN[:\\s]*([0-9]{12})", Pattern.CASE_INSENSITIVE);
        Matcher uanMatcher = uanPattern.matcher(text);
        if (uanMatcher.find()) {
            salarySlip.setUan(uanMatcher.group(1));
            fieldConfidence.put("uan", 0.95);
            logs.append("✓ UAN extracted\n");
        }
    }

    /**
     * Extract month and year
     */
    private void extractMonthYear(String text, MonthlySalarySlip salarySlip,
                                   Map<String, Double> fieldConfidence,
                                   StringBuilder logs, StringBuilder errors) {
        // Try various date patterns
        Pattern[] patterns = {
                Pattern.compile("(?:Month|Period|For)[:\\s]*(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-z]*[\\s,-]*(\\d{4})", Pattern.CASE_INSENSITIVE),
                Pattern.compile("(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-z]*[\\s,-]*(\\d{4})", Pattern.CASE_INSENSITIVE),
                Pattern.compile("(\\d{1,2})/(\\d{4})|\\((\\d{1,2})/(\\d{4})\\)"),
                Pattern.compile("(\\d{4})-(\\d{2})")
        };

        for (Pattern pattern : patterns) {
            Matcher matcher = pattern.matcher(text);
            if (matcher.find()) {
                try {
                    if (pattern.pattern().contains("Jan|Feb")) {
                        // Month name pattern
                        String monthName = matcher.group(1);
                        int year = Integer.parseInt(matcher.group(2));
                        int month = getMonthNumber(monthName);
                        salarySlip.setMonth(month);
                        salarySlip.setYear(year);
                        fieldConfidence.put("month", 0.95);
                        fieldConfidence.put("year", 0.95);
                        logs.append(String.format("✓ Month/Year extracted: %s-%d\n", monthName, year));
                        return;
                    } else if (matcher.group(1).length() <= 2) {
                        // MM/YYYY pattern
                        int month = Integer.parseInt(matcher.group(1));
                        int year = Integer.parseInt(matcher.group(2));
                        salarySlip.setMonth(month);
                        salarySlip.setYear(year);
                        fieldConfidence.put("month", 0.90);
                        fieldConfidence.put("year", 0.90);
                        logs.append(String.format("✓ Month/Year extracted: %02d/%d\n", month, year));
                        return;
                    }
                } catch (Exception e) {
                    // Continue to next pattern
                }
            }
        }

        errors.append("✗ Month/Year not found\n");
    }

    /**
     * Calculate totals and validate
     */
    private void calculateTotalsAndValidate(MonthlySalarySlip salarySlip,
                                            Map<String, Double> fieldConfidence,
                                            StringBuilder logs, StringBuilder warnings) {
        // Calculate gross if not extracted
        if (salarySlip.getGrossEarnings() == null) {
            BigDecimal calculated = BigDecimal.ZERO;
            if (salarySlip.getBasicSalary() != null) calculated = calculated.add(salarySlip.getBasicSalary());
            if (salarySlip.getHra() != null) calculated = calculated.add(salarySlip.getHra());
            if (salarySlip.getSpecialAllowance() != null) calculated = calculated.add(salarySlip.getSpecialAllowance());
            if (salarySlip.getConveyanceAllowance() != null) calculated = calculated.add(salarySlip.getConveyanceAllowance());
            if (salarySlip.getMedicalAllowance() != null) calculated = calculated.add(salarySlip.getMedicalAllowance());
            if (salarySlip.getLta() != null) calculated = calculated.add(salarySlip.getLta());
            if (salarySlip.getBonus() != null) calculated = calculated.add(salarySlip.getBonus());

            if (calculated.compareTo(BigDecimal.ZERO) > 0) {
                salarySlip.setGrossEarnings(calculated);
                fieldConfidence.put("grossEarnings", 0.70);
                logs.append("✓ Gross Earnings calculated\n");
            }
        }

        // Calculate total deductions if not extracted
        if (salarySlip.getTotalDeductions() == null) {
            BigDecimal calculated = BigDecimal.ZERO;
            if (salarySlip.getEpfEmployee() != null) calculated = calculated.add(salarySlip.getEpfEmployee());
            if (salarySlip.getProfessionalTax() != null) calculated = calculated.add(salarySlip.getProfessionalTax());
            if (salarySlip.getTds() != null) calculated = calculated.add(salarySlip.getTds());
            if (salarySlip.getEsi() != null) calculated = calculated.add(salarySlip.getEsi());

            if (calculated.compareTo(BigDecimal.ZERO) > 0) {
                salarySlip.setTotalDeductions(calculated);
                fieldConfidence.put("totalDeductions", 0.70);
                logs.append("✓ Total Deductions calculated\n");
            }
        }

        // Calculate net pay if not extracted
        if (salarySlip.getNetPay() == null) {
            if (salarySlip.getGrossEarnings() != null && salarySlip.getTotalDeductions() != null) {
                BigDecimal netPay = salarySlip.getGrossEarnings().subtract(salarySlip.getTotalDeductions());
                salarySlip.setNetPay(netPay);
                fieldConfidence.put("netPay", 0.70);
                logs.append("✓ Net Pay calculated\n");
            }
        }

        // Validate calculations
        if (salarySlip.getGrossEarnings() != null && salarySlip.getTotalDeductions() != null && salarySlip.getNetPay() != null) {
            BigDecimal expected = salarySlip.getGrossEarnings().subtract(salarySlip.getTotalDeductions());
            BigDecimal difference = expected.subtract(salarySlip.getNetPay()).abs();
            if (difference.compareTo(new BigDecimal("10")) > 0) {
                warnings.append(String.format("⚠️ Net Pay calculation mismatch: Expected %.2f, Got %.2f\n",
                        expected, salarySlip.getNetPay()));
            }
        }
    }

    /**
     * Extract amount with pattern and confidence
     */
    private BigDecimal extractAmountWithPattern(String text, String pattern,
                                                Map<String, Double> fieldConfidence,
                                                String fieldName, double confidence) {
        Pattern p = Pattern.compile(pattern + "[^0-9]*([0-9,]+\\.?[0-9]*)", Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(text);
        if (m.find()) {
            BigDecimal amount = parseAmount(m.group(1));
            if (amount != null) {
                fieldConfidence.put(fieldName, confidence);
                return amount;
            }
        }
        return null;
    }

    /**
     * Parse amount from region text
     */
    private BigDecimal parseAmountFromRegion(String regionText) {
        if (regionText == null || regionText.trim().isEmpty()) {
            return null;
        }
        Pattern amountPattern = Pattern.compile("([0-9,]+\\.?[0-9]*)");
        Matcher matcher = amountPattern.matcher(regionText);
        if (matcher.find()) {
            return parseAmount(matcher.group(1));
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
     * Get month number from name
     */
    private int getMonthNumber(String monthName) {
        String[] months = {"", "jan", "feb", "mar", "apr", "may", "jun",
                "jul", "aug", "sep", "oct", "nov", "dec"};
        String lower = monthName.toLowerCase();
        for (int i = 1; i < months.length; i++) {
            if (lower.startsWith(months[i])) {
                return i;
            }
        }
        return 1;
    }

    /**
     * Calculate overall confidence
     */
    private double calculateOverallConfidence(Map<String, Double> fieldConfidence) {
        if (fieldConfidence.isEmpty()) {
            return 0.0;
        }
        double sum = fieldConfidence.values().stream().mapToDouble(Double::doubleValue).sum();
        return sum / fieldConfidence.size();
    }

    /**
     * Count extracted fields
     */
    private int countExtractedFields(MonthlySalarySlip slip) {
        int count = 0;
        if (slip.getEmployeeId() != null) count++;
        if (slip.getEmployeeName() != null) count++;
        if (slip.getMonth() != null) count++;
        if (slip.getYear() != null) count++;
        if (slip.getBasicSalary() != null) count++;
        if (slip.getHra() != null) count++;
        if (slip.getSpecialAllowance() != null) count++;
        if (slip.getGrossEarnings() != null) count++;
        if (slip.getEpfEmployee() != null) count++;
        if (slip.getProfessionalTax() != null) count++;
        if (slip.getTds() != null) count++;
        if (slip.getTotalDeductions() != null) count++;
        if (slip.getNetPay() != null) count++;
        return count;
    }

    /**
     * Get total expected fields
     */
    private int countTotalFields() {
        int count = 0;
        for (Field field : MonthlySalarySlip.class.getDeclaredFields()) {
            if (field.getType().equals(String.class) || field.getType().equals(BigDecimal.class) || field.getType().equals(Integer.class)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Create temporary file
     */
    private File createTempFile(byte[] fileBytes) throws IOException {
        File tempFile = File.createTempFile("payslip_", ".pdf");
        java.nio.file.Files.write(tempFile.toPath(), fileBytes);
        return tempFile;
    }
}
