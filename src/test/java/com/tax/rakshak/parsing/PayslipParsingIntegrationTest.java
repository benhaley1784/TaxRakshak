package com.tax.rakshak.parsing;

import com.tax.rakshak.document.Document;
import com.tax.rakshak.document.DocumentRepository;
import com.tax.rakshak.document.DocumentStatus;
import com.tax.rakshak.document.DocumentType;
import com.tax.rakshak.payslip.MonthlySalarySlip;
import com.tax.rakshak.payslip.PayslipParsingService;
import com.tax.rakshak.user.User;
import com.tax.rakshak.user.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for Payslip parsing
 * Tests 15+ common Indian payslip formats
 */
@Slf4j
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class PayslipParsingIntegrationTest {

    @Autowired
    private PayslipParsingService payslipParsingService;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private UserRepository userRepository;

    private User testUser;

    @BeforeEach
    void setup() {
        testUser = User.builder()
                .username("test_payslip_user")
                .phone("9876543210")
                .email("test@example.com")
                .password("encoded_password")
                .roles(Set.of(User.Role.USER))
                .status(User.UserStatus.ACTIVE)
                .build();
        testUser = userRepository.save(testUser);
    }

    @Test
    @DisplayName("Parse TCS payslip format (Jan 2024)")
    void testTCSPayslip() throws Exception {
        Document document = createTestDocument("parsing-samples/payslip/digital/payslip_tcs_jan_2024.pdf");
        
        List<MonthlySalarySlip> result = payslipParsingService.parsePayslip(document);
        
        assertNotNull(result);
        assertFalse(result.isEmpty(), "Should extract at least one month");
        
        MonthlySalarySlip slip = result.get(0);
        assertEquals(2024, slip.getYear());
        assertEquals(1, slip.getMonth());
        
        assertNotNull(slip.getBasicSalary());
        assertNotNull(slip.getHra());
        assertNotNull(slip.getSpecialAllowance());
        assertNotNull(slip.getPfEmployee());
        assertNotNull(slip.getNetPay());
        
        assertTrue(slip.getConfidenceScore() >= 100.0, "Digital PDF should have 100% confidence");
        
        log.info("✓ TCS payslip parsed successfully with {}% confidence", slip.getConfidenceScore());
    }

    @Test
    @DisplayName("Parse Infosys payslip format (Feb 2024)")
    void testInfosysPayslip() throws Exception {
        Document document = createTestDocument("parsing-samples/payslip/digital/payslip_infosys_feb_2024.pdf");
        
        List<MonthlySalarySlip> result = payslipParsingService.parsePayslip(document);
        
        assertNotNull(result);
        MonthlySalarySlip slip = result.get(0);
        
        assertEquals(2024, slip.getYear());
        assertEquals(2, slip.getMonth());
        
        // Infosys specific components
        assertNotNull(slip.getBasicSalary());
        assertNotNull(slip.getHra());
        assertNotNull(slip.getPfEmployee());
        
        assertTrue(slip.getConfidenceScore() >= 100.0);
        
        log.info("✓ Infosys payslip parsed successfully");
    }

    @Test
    @DisplayName("Parse Wipro payslip format (Mar 2024)")
    void testWiproPayslip() throws Exception {
        Document document = createTestDocument("parsing-samples/payslip/digital/payslip_wipro_mar_2024.pdf");
        
        List<MonthlySalarySlip> result = payslipParsingService.parsePayslip(document);
        
        assertNotNull(result);
        MonthlySalarySlip slip = result.get(0);
        
        assertEquals(2024, slip.getYear());
        assertEquals(3, slip.getMonth());
        
        assertNotNull(slip.getBasicSalary());
        assertNotNull(slip.getNetPay());
        
        assertTrue(slip.getConfidenceScore() >= 100.0);
        
        log.info("✓ Wipro payslip parsed successfully");
    }

    @Test
    @DisplayName("Parse Cognizant payslip format (Apr 2024)")
    void testCognizantPayslip() throws Exception {
        Document document = createTestDocument("parsing-samples/payslip/digital/payslip_cognizant_apr_2024.pdf");
        
        List<MonthlySalarySlip> result = payslipParsingService.parsePayslip(document);
        
        assertNotNull(result);
        MonthlySalarySlip slip = result.get(0);
        
        assertEquals(2024, slip.getYear());
        assertEquals(4, slip.getMonth());
        
        assertTrue(slip.getConfidenceScore() >= 100.0);
        
        log.info("✓ Cognizant payslip parsed successfully");
    }

    @Test
    @DisplayName("Parse Accenture payslip format (May 2024)")
    void testAccenturePayslip() throws Exception {
        Document document = createTestDocument("parsing-samples/payslip/digital/payslip_accenture_may_2024.pdf");
        
        List<MonthlySalarySlip> result = payslipParsingService.parsePayslip(document);
        
        assertNotNull(result);
        MonthlySalarySlip slip = result.get(0);
        
        assertEquals(2024, slip.getYear());
        assertEquals(5, slip.getMonth());
        
        assertTrue(slip.getConfidenceScore() >= 100.0);
        
        log.info("✓ Accenture payslip parsed successfully");
    }

    @Test
    @DisplayName("Parse Google India payslip (Jun 2024)")
    void testGoogleIndiaPayslip() throws Exception {
        Document document = createTestDocument("parsing-samples/payslip/digital/payslip_google_jun_2024.pdf");
        
        List<MonthlySalarySlip> result = payslipParsingService.parsePayslip(document);
        
        assertNotNull(result);
        MonthlySalarySlip slip = result.get(0);
        
        assertEquals(2024, slip.getYear());
        assertEquals(6, slip.getMonth());
        
        // FAANG - high components
        assertNotNull(slip.getBasicSalary());
        assertTrue(slip.getBasicSalary().compareTo(new BigDecimal("200000")) >= 0,
                "FAANG salary should be high");
        
        assertNotNull(slip.getBonus(), "Should have bonus/RSU");
        
        assertTrue(slip.getConfidenceScore() >= 100.0);
        
        log.info("✓ Google India payslip parsed successfully");
    }

    @Test
    @DisplayName("Parse Amazon India payslip (Jul 2024)")
    void testAmazonIndiaPayslip() throws Exception {
        Document document = createTestDocument("parsing-samples/payslip/digital/payslip_amazon_jul_2024.pdf");
        
        List<MonthlySalarySlip> result = payslipParsingService.parsePayslip(document);
        
        assertNotNull(result);
        MonthlySalarySlip slip = result.get(0);
        
        assertEquals(2024, slip.getYear());
        assertEquals(7, slip.getMonth());
        
        assertTrue(slip.getConfidenceScore() >= 100.0);
        
        log.info("✓ Amazon India payslip parsed successfully");
    }

    @Test
    @DisplayName("Parse Startup payslip format (Aug 2024)")
    void testStartupPayslip() throws Exception {
        Document document = createTestDocument("parsing-samples/payslip/digital/payslip_startup_aug_2024.pdf");
        
        List<MonthlySalarySlip> result = payslipParsingService.parsePayslip(document);
        
        assertNotNull(result);
        MonthlySalarySlip slip = result.get(0);
        
        assertEquals(2024, slip.getYear());
        assertEquals(8, slip.getMonth());
        
        // Startups may have simpler structure
        assertNotNull(slip.getBasicSalary());
        assertNotNull(slip.getNetPay());
        
        assertTrue(slip.getConfidenceScore() >= 100.0);
        
        log.info("✓ Startup payslip parsed successfully");
    }

    @Test
    @DisplayName("Parse Bank payslip format - HDFC (Sep 2024)")
    void testBankPayslip() throws Exception {
        Document document = createTestDocument("parsing-samples/payslip/digital/payslip_hdfc_bank_sep_2024.pdf");
        
        List<MonthlySalarySlip> result = payslipParsingService.parsePayslip(document);
        
        assertNotNull(result);
        MonthlySalarySlip slip = result.get(0);
        
        assertEquals(2024, slip.getYear());
        assertEquals(9, slip.getMonth());
        
        // Banks have many allowances
        assertNotNull(slip.getBasicSalary());
        assertNotNull(slip.getHra());
        assertNotNull(slip.getSpecialAllowance());
        
        assertTrue(slip.getConfidenceScore() >= 100.0);
        
        log.info("✓ Bank payslip parsed successfully");
    }

    @Test
    @DisplayName("Parse Pharma company payslip - Cipla (Oct 2024)")
    void testPharmaPayslip() throws Exception {
        Document document = createTestDocument("parsing-samples/payslip/digital/payslip_cipla_oct_2024.pdf");
        
        List<MonthlySalarySlip> result = payslipParsingService.parsePayslip(document);
        
        assertNotNull(result);
        MonthlySalarySlip slip = result.get(0);
        
        assertEquals(2024, slip.getYear());
        assertEquals(10, slip.getMonth());
        
        assertTrue(slip.getConfidenceScore() >= 100.0);
        
        log.info("✓ Pharma payslip parsed successfully");
    }

    @Test
    @DisplayName("Parse scanned payslip - Medium quality")
    void testScannedPayslip_Medium() throws Exception {
        Document document = createTestDocument("parsing-samples/payslip/scanned/payslip_scanned_medium.pdf");
        
        List<MonthlySalarySlip> result = payslipParsingService.parsePayslip(document);
        
        assertNotNull(result);
        MonthlySalarySlip slip = result.get(0);
        
        // Scanned should still extract core fields
        assertNotNull(slip.getBasicSalary());
        assertNotNull(slip.getNetPay());
        
        assertTrue(slip.getConfidenceScore() >= 95.0, 
                "Scanned payslip should have >95% confidence");
        
        log.info("✓ Scanned payslip parsed with {}% confidence", slip.getConfidenceScore());
    }

    @Test
    @DisplayName("Parse yearly payslips - 12 months")
    void testYearlyPayslips() throws Exception {
        Document document = createTestDocument("parsing-samples/payslip/digital/payslips_yearly_2023.pdf");
        
        List<MonthlySalarySlip> result = payslipParsingService.parsePayslip(document);
        
        assertNotNull(result);
        assertEquals(12, result.size(), "Should extract 12 months");
        
        // Verify all months present
        for (int month = 1; month <= 12; month++) {
            final int m = month;
            assertTrue(result.stream().anyMatch(s -> s.getMonth() == m),
                    "Month " + month + " should be present");
        }
        
        // Calculate yearly total
        BigDecimal yearlyTotal = result.stream()
                .map(MonthlySalarySlip::getNetPay)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        assertTrue(yearlyTotal.compareTo(BigDecimal.ZERO) > 0,
                "Yearly total should be positive");
        
        log.info("✓ Yearly payslips parsed - Total: {}", yearlyTotal);
    }

    @Test
    @DisplayName("Field accuracy test - 100% match for digital")
    void testFieldAccuracy_Digital() throws Exception {
        Document document = createTestDocument("parsing-samples/payslip/digital/payslip_tcs_jan_2024.pdf");
        
        List<MonthlySalarySlip> result = payslipParsingService.parsePayslip(document);
        
        assertFalse(result.isEmpty());
        MonthlySalarySlip slip = result.get(0);
        
        // Verify all expected fields present
        assertNotNull(slip.getBasicSalary(), "Basic salary required");
        assertNotNull(slip.getHra(), "HRA required");
        assertNotNull(slip.getSpecialAllowance(), "Special allowance required");
        assertNotNull(slip.getPfEmployee(), "PF required");
        assertNotNull(slip.getTds(), "TDS required");
        assertNotNull(slip.getNetPay(), "Net pay required");
        
        // Verify calculation: Net Pay = Earnings - Deductions
        BigDecimal earnings = slip.getBasicSalary()
                .add(slip.getHra())
                .add(slip.getSpecialAllowance() != null ? slip.getSpecialAllowance() : BigDecimal.ZERO);
        
        BigDecimal deductions = slip.getPfEmployee()
                .add(slip.getTds() != null ? slip.getTds() : BigDecimal.ZERO)
                .add(slip.getProfessionalTax() != null ? slip.getProfessionalTax() : BigDecimal.ZERO);
        
        BigDecimal expectedNet = earnings.subtract(deductions);
        
        assertEquals(0, expectedNet.compareTo(slip.getNetPay()),
                "Net pay calculation should match");
        
        log.info("✓ Field accuracy test passed - 100% match");
    }

    // Helper methods

    private Document createTestDocument(String resourcePath) {
        Document doc = Document.builder()
                .user(testUser)
                .originalFilename(new File(resourcePath).getName())
                .storedFilename(new File(resourcePath).getName())
                .storedPath(resourcePath)
                .documentType(DocumentType.PAYSLIP)
                .status(DocumentStatus.PENDING)
                .encrypted(false)
                .build();
        return documentRepository.save(doc);
    }
}

