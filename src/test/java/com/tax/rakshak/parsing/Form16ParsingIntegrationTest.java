package com.tax.rakshak.parsing;

import com.tax.rakshak.document.Document;
import com.tax.rakshak.document.DocumentRepository;
import com.tax.rakshak.document.DocumentStatus;
import com.tax.rakshak.document.DocumentType;
import com.tax.rakshak.form16.Form16Data;
import com.tax.rakshak.form16.Form16ParsingService;
import com.tax.rakshak.user.User;
import com.tax.rakshak.user.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for Form16 parsing
 * Tests with real anonymized PDFs to ensure production readiness
 */
@Slf4j
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class Form16ParsingIntegrationTest {

    @Autowired
    private Form16ParsingService form16ParsingService;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private UserRepository userRepository;

    private User testUser;

    @BeforeEach
    void setup() {
        // Create test user
        testUser = User.builder()
                .username("test_form16_user")
                .phone("9876543210")
                .email("test@example.com")
                .password("encoded_password")
                .roles(Set.of(User.Role.USER))
                .status(User.UserStatus.ACTIVE)
                .build();
        testUser = userRepository.save(testUser);
    }

    @Test
    @DisplayName("Parse digital Form16 - IT Company Format (FY 2023-24)")
    void testDigitalForm16_ITCompany_2023_24() throws Exception {
        // Arrange
        Document document = createTestDocument("parsing-samples/form16/digital/form16_it_company_2023_24.pdf");
        
        // Act
        Form16Data result = form16ParsingService.parseForm16(document);
        
        // Assert - Part A Fields
        assertNotNull(result, "Form16Data should not be null");
        assertEquals("DELM12345F", result.getEmployerTAN(), "TAN should match");
        assertEquals("ABCDE1234F", result.getEmployerPAN(), "Employer PAN should match");
        assertEquals("Tech Solutions Pvt Ltd", result.getEmployerName(), "Employer name should match");
        
        assertEquals("ABCDE1234F", result.getEmployeePAN(), "Employee PAN should match");
        assertEquals("John Doe", result.getEmployeeName(), "Employee name should match");
        
        // Assert - Part B Fields
        assertNotNull(result.getGrossSalary(), "Gross salary should not be null");
        assertTrue(result.getGrossSalary().compareTo(new BigDecimal("1200000")) == 0, 
                "Gross salary should be 12,00,000");
        
        // Assert - Exemptions u/s 10
        assertNotNull(result.getHraExemption(), "HRA exemption should not be null");
        assertTrue(result.getHraExemption().compareTo(new BigDecimal("150000")) == 0,
                "HRA exemption should be 1,50,000");
        
        // Assert - Chapter VI-A Deductions
        assertNotNull(result.getDeduction80C(), "80C deduction should not be null");
        assertTrue(result.getDeduction80C().compareTo(new BigDecimal("150000")) == 0,
                "80C deduction should be 1,50,000");
        
        assertNotNull(result.getDeduction80D(), "80D deduction should not be null");
        assertTrue(result.getDeduction80D().compareTo(new BigDecimal("25000")) == 0,
                "80D deduction should be 25,000");
        
        // Assert - TDS
        assertNotNull(result.getTdsDeducted(), "TDS should not be null");
        assertTrue(result.getTdsDeducted().compareTo(new BigDecimal("85000")) >= 0,
                "TDS should be at least 85,000");
        
        // Assert - Metadata
        assertEquals("2023-24", result.getFinancialYear(), "Financial year should be 2023-24");
        assertTrue(result.getConfidenceScore() >= 100.0, 
                "Digital PDF should have 100% confidence");
        assertTrue(result.getIsDigitalPdf(), "Should be marked as digital PDF");
        
        log.info("✓ Digital Form16 IT Company 2023-24 parsed successfully with {}% confidence", 
                result.getConfidenceScore());
    }

    @Test
    @DisplayName("Parse digital Form16 - Bank Format (FY 2024-25)")
    void testDigitalForm16_Bank_2024_25() throws Exception {
        // Arrange
        Document document = createTestDocument("parsing-samples/form16/digital/form16_bank_2024_25.pdf");
        
        // Act
        Form16Data result = form16ParsingService.parseForm16(document);
        
        // Assert
        assertNotNull(result);
        assertEquals("DELM67890F", result.getEmployerTAN());
        assertEquals("XYZAB5678G", result.getEmployerPAN());
        assertEquals("National Bank Ltd", result.getEmployerName());
        
        assertEquals("PQRST9876K", result.getEmployeePAN());
        assertEquals("Jane Smith", result.getEmployeeName());
        
        // Bank specific - higher allowances
        assertNotNull(result.getGrossSalary());
        assertTrue(result.getGrossSalary().compareTo(new BigDecimal("1800000")) == 0);
        
        // Multiple deductions
        assertNotNull(result.getDeduction80C());
        assertNotNull(result.getDeduction80CCD1B());
        assertNotNull(result.getDeduction80D());
        
        assertEquals("2024-25", result.getFinancialYear());
        assertTrue(result.getConfidenceScore() >= 100.0);
        
        log.info("✓ Digital Form16 Bank 2024-25 parsed successfully");
    }

    @Test
    @DisplayName("Parse digital Form16 - Manufacturing Company (FY 2022-23)")
    void testDigitalForm16_Manufacturing_2022_23() throws Exception {
        Document document = createTestDocument("parsing-samples/form16/digital/form16_manufacturing_2022_23.pdf");
        
        Form16Data result = form16ParsingService.parseForm16(document);
        
        assertNotNull(result);
        assertEquals("2022-23", result.getFinancialYear());
        
        // Manufacturing companies often have different allowance structures
        assertNotNull(result.getGrossSalary());
        assertNotNull(result.getStandardDeduction());
        
        // Professional tax is common in manufacturing
        assertNotNull(result.getProfessionalTax());
        
        assertTrue(result.getConfidenceScore() >= 100.0);
        
        log.info("✓ Digital Form16 Manufacturing 2022-23 parsed successfully");
    }

    @Test
    @DisplayName("Parse digital Form16 - Startup Format (FY 2023-24)")
    void testDigitalForm16_Startup_2023_24() throws Exception {
        Document document = createTestDocument("parsing-samples/form16/digital/form16_startup_2023_24.pdf");
        
        Form16Data result = form16ParsingService.parseForm16(document);
        
        assertNotNull(result);
        assertEquals("2023-24", result.getFinancialYear());
        
        // Startups may have lower deductions
        assertNotNull(result.getGrossSalary());
        
        assertTrue(result.getConfidenceScore() >= 100.0);
        
        log.info("✓ Digital Form16 Startup 2023-24 parsed successfully");
    }

    @Test
    @DisplayName("Parse digital Form16 - FAANG Format (FY 2024-25)")
    void testDigitalForm16_FAANG_2024_25() throws Exception {
        Document document = createTestDocument("parsing-samples/form16/digital/form16_faang_2024_25.pdf");
        
        Form16Data result = form16ParsingService.parseForm16(document);
        
        assertNotNull(result);
        assertEquals("2024-25", result.getFinancialYear());
        
        // FAANG companies - high salaries
        assertNotNull(result.getGrossSalary());
        assertTrue(result.getGrossSalary().compareTo(new BigDecimal("3000000")) >= 0,
                "FAANG salary should be high");
        
        // RSUs and bonuses
        assertNotNull(result.getOtherIncome());
        
        assertTrue(result.getConfidenceScore() >= 100.0);
        
        log.info("✓ Digital Form16 FAANG 2024-25 parsed successfully");
    }

    @Test
    @DisplayName("Parse scanned Form16 - Old format (FY 2021-22)")
    void testScannedForm16_Old_2021_22() throws Exception {
        Document document = createTestDocument("parsing-samples/form16/scanned/form16_scanned_old_2021_22.pdf");
        
        Form16Data result = form16ParsingService.parseForm16(document);
        
        assertNotNull(result);
        assertEquals("2021-22", result.getFinancialYear());
        
        // Scanned PDFs - OCR confidence
        assertFalse(result.getIsDigitalPdf(), "Should be scanned PDF");
        assertTrue(result.getConfidenceScore() >= 95.0, 
                "Scanned PDF should have >95% confidence");
        
        // Core fields should still be extracted
        assertNotNull(result.getEmployerTAN(), "TAN should be extracted");
        assertNotNull(result.getEmployeePAN(), "PAN should be extracted");
        assertNotNull(result.getGrossSalary(), "Gross salary should be extracted");
        
        log.info("✓ Scanned Form16 Old 2021-22 parsed with {}% confidence", 
                result.getConfidenceScore());
    }

    @Test
    @DisplayName("Parse scanned Form16 - Medium quality (FY 2022-23)")
    void testScannedForm16_MediumQuality_2022_23() throws Exception {
        Document document = createTestDocument("parsing-samples/form16/scanned/form16_scanned_medium_2022_23.pdf");
        
        Form16Data result = form16ParsingService.parseForm16(document);
        
        assertNotNull(result);
        assertFalse(result.getIsDigitalPdf());
        assertTrue(result.getConfidenceScore() >= 95.0);
        
        // Verify critical fields
        assertNotNull(result.getEmployeePAN());
        assertNotNull(result.getGrossSalary());
        assertNotNull(result.getTdsDeducted());
        
        log.info("✓ Scanned Form16 Medium Quality parsed with {}% confidence", 
                result.getConfidenceScore());
    }

    @Test
    @DisplayName("Parse scanned Form16 - Poor quality (FY 2020-21)")
    void testScannedForm16_PoorQuality_2020_21() throws Exception {
        Document document = createTestDocument("parsing-samples/form16/scanned/form16_scanned_poor_2020_21.pdf");
        
        Form16Data result = form16ParsingService.parseForm16(document);
        
        assertNotNull(result);
        assertFalse(result.getIsDigitalPdf());
        
        // Poor quality might have lower confidence but should still extract key fields
        assertTrue(result.getConfidenceScore() >= 90.0, 
                "Even poor quality should have >90% confidence");
        
        // At minimum, PAN and financial year should be extracted
        assertNotNull(result.getEmployeePAN(), "PAN is critical");
        assertNotNull(result.getFinancialYear(), "Financial year is critical");
        
        log.info("✓ Scanned Form16 Poor Quality parsed with {}% confidence", 
                result.getConfidenceScore());
    }

    @Test
    @DisplayName("Parse Form16 - Multiple employers (FY 2023-24)")
    void testForm16_MultipleEmployers() throws Exception {
        Document document = createTestDocument("parsing-samples/form16/digital/form16_multiple_employers_2023_24.pdf");
        
        Form16Data result = form16ParsingService.parseForm16(document);
        
        assertNotNull(result);
        
        // When user has multiple employers, Form16 might show previous employment
        assertNotNull(result.getPreviousEmployerDetails());
        
        log.info("✓ Form16 Multiple Employers parsed successfully");
    }

    @Test
    @DisplayName("Parse Form16 - Maximum deductions (FY 2023-24)")
    void testForm16_MaximumDeductions() throws Exception {
        Document document = createTestDocument("parsing-samples/form16/digital/form16_max_deductions_2023_24.pdf");
        
        Form16Data result = form16ParsingService.parseForm16(document);
        
        assertNotNull(result);
        
        // User claiming all possible deductions
        assertNotNull(result.getDeduction80C());
        assertEquals(new BigDecimal("150000"), result.getDeduction80C(), 
                "80C should be maxed at 1.5L");
        
        assertNotNull(result.getDeduction80CCD1B());
        assertEquals(new BigDecimal("50000"), result.getDeduction80CCD1B(),
                "80CCD1B should be maxed at 50K");
        
        assertNotNull(result.getDeduction80D());
        assertNotNull(result.getDeduction80E());
        assertNotNull(result.getDeduction80G());
        
        log.info("✓ Form16 Maximum Deductions parsed successfully");
    }

    @Test
    @DisplayName("Field accuracy test - 100% match for digital PDF")
    void testFieldAccuracy_Digital() throws Exception {
        Document document = createTestDocument("parsing-samples/form16/digital/form16_it_company_2023_24.pdf");
        
        Form16Data result = form16ParsingService.parseForm16(document);
        
        // Create expected data
        ExpectedForm16Data expected = ExpectedForm16Data.builder()
                .employerTAN("DELM12345F")
                .employerPAN("ABCDE1234F")
                .employerName("Tech Solutions Pvt Ltd")
                .employeePAN("ABCDE1234F")
                .employeeName("John Doe")
                .grossSalary(new BigDecimal("1200000"))
                .hraExemption(new BigDecimal("150000"))
                .deduction80C(new BigDecimal("150000"))
                .deduction80D(new BigDecimal("25000"))
                .tdsDeducted(new BigDecimal("85000"))
                .financialYear("2023-24")
                .build();
        
        // Assert 100% field match
        assertFieldMatch(expected, result, 100.0);
        
        log.info("✓ Field accuracy test passed - 100% match");
    }

    @Test
    @DisplayName("Field accuracy test - >95% match for scanned PDF")
    void testFieldAccuracy_Scanned() throws Exception {
        Document document = createTestDocument("parsing-samples/form16/scanned/form16_scanned_medium_2022_23.pdf");
        
        Form16Data result = form16ParsingService.parseForm16(document);
        
        ExpectedForm16Data expected = ExpectedForm16Data.builder()
                .employerTAN("DELM11111F")
                .employeePAN("MNOPQ5555K")
                .grossSalary(new BigDecimal("900000"))
                .tdsDeducted(new BigDecimal("45000"))
                .financialYear("2022-23")
                .build();
        
        // Assert >95% field match
        assertFieldMatch(expected, result, 95.0);
        
        log.info("✓ Field accuracy test passed - >95% match");
    }

    // Helper methods

    private Document createTestDocument(String resourcePath) {
        Document doc = Document.builder()
                .user(testUser)
                .originalFilename(new File(resourcePath).getName())
                .storedFilename(new File(resourcePath).getName())
                .storedPath(resourcePath)
                .documentType(DocumentType.FORM16)
                .status(DocumentStatus.PENDING)
                .encrypted(false)
                .build();
        return documentRepository.save(doc);
    }

    private void assertFieldMatch(ExpectedForm16Data expected, Form16Data actual, double minAccuracy) {
        int totalFields = 0;
        int matchedFields = 0;

        // Check each field
        if (expected.getEmployerTAN() != null) {
            totalFields++;
            if (expected.getEmployerTAN().equals(actual.getEmployerTAN())) {
                matchedFields++;
            } else {
                log.warn("TAN mismatch: expected={}, actual={}", 
                        expected.getEmployerTAN(), actual.getEmployerTAN());
            }
        }

        if (expected.getEmployerPAN() != null) {
            totalFields++;
            if (expected.getEmployerPAN().equals(actual.getEmployerPAN())) {
                matchedFields++;
            }
        }

        if (expected.getEmployeePAN() != null) {
            totalFields++;
            if (expected.getEmployeePAN().equals(actual.getEmployeePAN())) {
                matchedFields++;
            }
        }

        if (expected.getGrossSalary() != null) {
            totalFields++;
            if (actual.getGrossSalary() != null && 
                expected.getGrossSalary().compareTo(actual.getGrossSalary()) == 0) {
                matchedFields++;
            }
        }

        if (expected.getTdsDeducted() != null) {
            totalFields++;
            if (actual.getTdsDeducted() != null && 
                expected.getTdsDeducted().compareTo(actual.getTdsDeducted()) == 0) {
                matchedFields++;
            }
        }

        if (expected.getFinancialYear() != null) {
            totalFields++;
            if (expected.getFinancialYear().equals(actual.getFinancialYear())) {
                matchedFields++;
            }
        }

        double accuracy = (matchedFields * 100.0) / totalFields;
        assertTrue(accuracy >= minAccuracy, 
                String.format("Field accuracy %.2f%% is below required %.2f%%", accuracy, minAccuracy));
        
        log.info("Field accuracy: {}/{}  ({}%)", matchedFields, totalFields, accuracy);
    }

    /**
     * Expected data holder for testing
     */
    @lombok.Data
    @lombok.Builder
    private static class ExpectedForm16Data {
        private String employerTAN;
        private String employerPAN;
        private String employerName;
        private String employeePAN;
        private String employeeName;
        private BigDecimal grossSalary;
        private BigDecimal hraExemption;
        private BigDecimal deduction80C;
        private BigDecimal deduction80D;
        private BigDecimal tdsDeducted;
        private String financialYear;
    }
}

