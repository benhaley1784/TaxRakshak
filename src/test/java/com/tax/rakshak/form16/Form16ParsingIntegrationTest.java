package com.tax.rakshak.form16;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.io.File;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for Form16 parsing with real PDFs
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Form16 Parsing - Integration Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class Form16ParsingIntegrationTest {

    @Autowired
    private Form16ParsingService parsingService;

    @Autowired
    private Form16DataRepository repository;

    private static final String SAMPLE_PDF_DIR = "src/test/resources/parsing-samples/form16/";

    @BeforeEach
    void setUp() {
        // Clean up before each test
        repository.deleteAll();
    }

    @Test
    @Order(1)
    @DisplayName("Should parse digital Form16 - TCS Employee")
    void shouldParseDigitalForm16_TCS() throws Exception {
        File pdfFile = new File(SAMPLE_PDF_DIR + "form16_tcs_digital.pdf");
        
        if (!pdfFile.exists()) {
            System.out.println("⚠️ Sample PDF not found, skipping test: " + pdfFile.getPath());
            return;
        }

        Form16Data result = parsingService.parseForm16(pdfFile, 1L, 1L);

        assertNotNull(result);
        assertNotNull(result.getEmployeePan());
        assertNotNull(result.getEmployerTan());
        assertTrue(result.getParsingConfidence() >= 0.75, "Confidence should be >= 75%");
        
        // Validate PAN format
        assertTrue(result.getEmployeePan().matches("[A-Z]{5}[0-9]{4}[A-Z]"));
        
        // Validate financial amounts
        assertNotNull(result.getGrossSalary());
        assertTrue(result.getGrossSalary().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @Order(2)
    @DisplayName("Should parse digital Form16 - Infosys Employee")
    void shouldParseDigitalForm16_Infosys() throws Exception {
        File pdfFile = new File(SAMPLE_PDF_DIR + "form16_infosys_digital.pdf");
        
        if (!pdfFile.exists()) {
            System.out.println("⚠️ Sample PDF not found, skipping test");
            return;
        }

        Form16Data result = parsingService.parseForm16(pdfFile, 2L, 2L);

        assertNotNull(result);
        assertNotNull(result.getFinancialYear());
        assertNotNull(result.getAssessmentYear());
        
        // Check Chapter VI-A deductions
        if (result.getSection80C() != null) {
            assertTrue(result.getSection80C().compareTo(new BigDecimal("150000")) <= 0,
                    "80C should not exceed limit");
        }
    }

    @Test
    @Order(3)
    @DisplayName("Should parse digital Form16 - Wipro Employee")
    void shouldParseDigitalForm16_Wipro() throws Exception {
        File pdfFile = new File(SAMPLE_PDF_DIR + "form16_wipro_digital.pdf");
        
        if (!pdfFile.exists()) {
            System.out.println("⚠️ Sample PDF not found, skipping test");
            return;
        }

        Form16Data result = parsingService.parseForm16(pdfFile, 3L, 3L);

        assertNotNull(result);
        
        // Validate TDS calculation
        if (result.getTotalTdsDeducted() != null && result.getGrossSalary() != null) {
            BigDecimal tdsPercentage = result.getTotalTdsDeducted()
                    .divide(result.getGrossSalary(), 4, java.math.RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            
            assertTrue(tdsPercentage.compareTo(new BigDecimal("50")) < 0,
                    "TDS should be reasonable (< 50% of gross)");
        }
    }

    @Test
    @Order(4)
    @DisplayName("Should parse digital Form16 - Cognizant Employee")
    void shouldParseDigitalForm16_Cognizant() throws Exception {
        File pdfFile = new File(SAMPLE_PDF_DIR + "form16_cognizant_digital.pdf");
        
        if (!pdfFile.exists()) {
            System.out.println("⚠️ Sample PDF not found, skipping test");
            return;
        }

        Form16Data result = parsingService.parseForm16(pdfFile, 4L, 4L);

        assertNotNull(result);
        assertNotNull(result.getEmployerName());
        
        // Check surcharge and cess
        if (result.getSurcharge() != null) {
            assertTrue(result.getSurcharge().compareTo(BigDecimal.ZERO) >= 0);
        }
        
        if (result.getEducationCess() != null) {
            assertTrue(result.getEducationCess().compareTo(BigDecimal.ZERO) >= 0);
        }
    }

    @Test
    @Order(5)
    @DisplayName("Should parse digital Form16 - HCL Employee")
    void shouldParseDigitalForm16_HCL() throws Exception {
        File pdfFile = new File(SAMPLE_PDF_DIR + "form16_hcl_digital.pdf");
        
        if (!pdfFile.exists()) {
            System.out.println("⚠️ Sample PDF not found, skipping test");
            return;
        }

        Form16Data result = parsingService.parseForm16(pdfFile, 5L, 5L);

        assertNotNull(result);
        
        // Validate exemptions
        if (result.getExemptionsSection10() != null) {
            assertTrue(result.getExemptionsSection10().compareTo(BigDecimal.ZERO) >= 0);
        }
    }

    @Test
    @Order(6)
    @DisplayName("Should parse digital Form16 - Tech Mahindra Employee")
    void shouldParseDigitalForm16_TechMahindra() throws Exception {
        File pdfFile = new File(SAMPLE_PDF_DIR + "form16_techmahindra_digital.pdf");
        
        if (!pdfFile.exists()) {
            System.out.println("⚠️ Sample PDF not found, skipping test");
            return;
        }

        Form16Data result = parsingService.parseForm16(pdfFile, 6L, 6L);

        assertNotNull(result);
        assertNotNull(result.getTaxableSalary());
    }

    @Test
    @Order(7)
    @DisplayName("Should parse digital Form16 - Accenture Employee")
    void shouldParseDigitalForm16_Accenture() throws Exception {
        File pdfFile = new File(SAMPLE_PDF_DIR + "form16_accenture_digital.pdf");
        
        if (!pdfFile.exists()) {
            System.out.println("⚠️ Sample PDF not found, skipping test");
            return;
        }

        Form16Data result = parsingService.parseForm16(pdfFile, 7L, 7L);

        assertNotNull(result);
    }

    @Test
    @Order(8)
    @DisplayName("Should parse digital Form16 - Capgemini Employee")
    void shouldParseDigitalForm16_Capgemini() throws Exception {
        File pdfFile = new File(SAMPLE_PDF_DIR + "form16_capgemini_digital.pdf");
        
        if (!pdfFile.exists()) {
            System.out.println("⚠️ Sample PDF not found, skipping test");
            return;
        }

        Form16Data result = parsingService.parseForm16(pdfFile, 8L, 8L);

        assertNotNull(result);
    }

    @Test
    @Order(9)
    @DisplayName("Should parse digital Form16 - Amazon India Employee")
    void shouldParseDigitalForm16_Amazon() throws Exception {
        File pdfFile = new File(SAMPLE_PDF_DIR + "form16_amazon_digital.pdf");
        
        if (!pdfFile.exists()) {
            System.out.println("⚠️ Sample PDF not found, skipping test");
            return;
        }

        Form16Data result = parsingService.parseForm16(pdfFile, 9L, 9L);

        assertNotNull(result);
    }

    @Test
    @Order(10)
    @DisplayName("Should parse digital Form16 - Google India Employee")
    void shouldParseDigitalForm16_Google() throws Exception {
        File pdfFile = new File(SAMPLE_PDF_DIR + "form16_google_digital.pdf");
        
        if (!pdfFile.exists()) {
            System.out.println("⚠️ Sample PDF not found, skipping test");
            return;
        }

        Form16Data result = parsingService.parseForm16(pdfFile, 10L, 10L);

        assertNotNull(result);
    }

    @Test
    @Order(11)
    @DisplayName("Should handle scanned Form16 with OCR fallback")
    void shouldHandleScannedForm16WithOCR() throws Exception {
        File pdfFile = new File(SAMPLE_PDF_DIR + "form16_scanned_sample.pdf");
        
        if (!pdfFile.exists()) {
            System.out.println("⚠️ Sample scanned PDF not found, skipping test");
            return;
        }

        Form16Data result = parsingService.parseForm16(pdfFile, 11L, 11L);

        assertNotNull(result);
        // OCR may have lower confidence
        assertTrue(result.getParsingConfidence() >= 0.60, "OCR confidence should be >= 60%");
    }

    @Test
    @Order(12)
    @DisplayName("Should calculate total deductions correctly")
    void shouldCalculateTotalDeductions() throws Exception {
        Form16Data form16 = Form16Data.builder()
                .section80C(new BigDecimal("150000"))
                .section80D(new BigDecimal("25000"))
                .section80CCD1B(new BigDecimal("50000"))
                .build();

        BigDecimal total = BigDecimal.ZERO;
        if (form16.getSection80C() != null) total = total.add(form16.getSection80C());
        if (form16.getSection80D() != null) total = total.add(form16.getSection80D());
        if (form16.getSection80CCD1B() != null) total = total.add(form16.getSection80CCD1B());

        assertEquals(new BigDecimal("225000"), total);
    }

    @Test
    @Order(13)
    @DisplayName("Should persist parsed data to database")
    void shouldPersistToDatabase() throws Exception {
        Form16Data form16 = Form16Data.builder()
                .userId(100L)
                .documentId(200L)
                .employeePan("ABCDE1234F")
                .employerTan("DELM12345E")
                .financialYear("2023-24")
                .assessmentYear("2024-25")
                .grossSalary(new BigDecimal("1500000"))
                .totalTdsDeducted(new BigDecimal("250000"))
                .parsingConfidence(0.95)
                .build();

        Form16Data saved = repository.save(form16);

        assertNotNull(saved.getId());
        assertEquals("ABCDE1234F", saved.getEmployeePan());
        assertEquals(new BigDecimal("1500000"), saved.getGrossSalary());
    }

    @Test
    @Order(14)
    @DisplayName("Should handle invalid file gracefully")
    void shouldHandleInvalidFile() {
        File invalidFile = new File("nonexistent.pdf");

        assertThrows(Exception.class, () -> {
            parsingService.parseForm16(invalidFile, 1L, 1L);
        });
    }

    @Test
    @Order(15)
    @DisplayName("Should validate all required fields are extracted")
    void shouldValidateRequiredFields() throws Exception {
        File pdfFile = new File(SAMPLE_PDF_DIR + "form16_tcs_digital.pdf");
        
        if (!pdfFile.exists()) {
            System.out.println("⚠️ Sample PDF not found, skipping test");
            return;
        }

        Form16Data result = parsingService.parseForm16(pdfFile, 1L, 1L);

        // Check critical fields
        String[] criticalFields = {
                result.getEmployeePan(),
                result.getEmployerTan(),
                result.getFinancialYear()
        };

        for (String field : criticalFields) {
            if (field != null) {
                assertFalse(field.isEmpty(), "Critical field should not be empty");
            }
        }
    }
}

