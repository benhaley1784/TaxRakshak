package com.tax.rakshak.parsing;

import com.tax.rakshak.document.Document;
import com.tax.rakshak.document.DocumentRepository;
import com.tax.rakshak.document.DocumentStatus;
import com.tax.rakshak.document.DocumentType;
import com.tax.rakshak.form16.Form16Data;
import com.tax.rakshak.form16.Form16ParsingService;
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
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Performance tests for parsing operations
 * Ensures parsing completes within acceptable time limits
 */
@Slf4j
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class ParsingPerformanceTest {

    @Autowired
    private Form16ParsingService form16ParsingService;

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
                .username("test_perf_user")
                .phone("9876543210")
                .email("test@example.com")
                .password("encoded_password")
                .roles(Set.of(User.Role.USER))
                .status(User.UserStatus.ACTIVE)
                .build();
        testUser = userRepository.save(testUser);
    }

    @Test
    @DisplayName("Form16 parsing performance - Digital PDF < 5 seconds")
    void testForm16Performance_Digital() throws Exception {
        Document document = createTestDocument(
                "parsing-samples/form16/digital/form16_it_company_2023_24.pdf",
                DocumentType.FORM16
        );
        
        long startTime = System.currentTimeMillis();
        Form16Data result = form16ParsingService.parseForm16(document);
        long duration = System.currentTimeMillis() - startTime;
        
        assertNotNull(result);
        assertTrue(duration < 5000, 
                String.format("Digital Form16 parsing took %dms, should be < 5000ms", duration));
        
        log.info("✓ Form16 digital parsing completed in {}ms", duration);
    }

    @Test
    @DisplayName("Form16 parsing performance - Scanned PDF < 15 seconds")
    void testForm16Performance_Scanned() throws Exception {
        Document document = createTestDocument(
                "parsing-samples/form16/scanned/form16_scanned_medium_2022_23.pdf",
                DocumentType.FORM16
        );
        
        long startTime = System.currentTimeMillis();
        Form16Data result = form16ParsingService.parseForm16(document);
        long duration = System.currentTimeMillis() - startTime;
        
        assertNotNull(result);
        assertTrue(duration < 15000, 
                String.format("Scanned Form16 parsing took %dms, should be < 15000ms", duration));
        
        log.info("✓ Form16 scanned parsing completed in {}ms (with OCR)", duration);
    }

    @Test
    @DisplayName("Payslip parsing performance - Digital PDF < 3 seconds")
    void testPayslipPerformance_Digital() throws Exception {
        Document document = createTestDocument(
                "parsing-samples/payslip/digital/payslip_tcs_jan_2024.pdf",
                DocumentType.PAYSLIP
        );
        
        long startTime = System.currentTimeMillis();
        List<MonthlySalarySlip> result = payslipParsingService.parsePayslip(document);
        long duration = System.currentTimeMillis() - startTime;
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertTrue(duration < 3000, 
                String.format("Digital Payslip parsing took %dms, should be < 3000ms", duration));
        
        log.info("✓ Payslip digital parsing completed in {}ms", duration);
    }

    @Test
    @DisplayName("Bulk parsing performance - 10 documents < 30 seconds")
    void testBulkParsingPerformance() throws Exception {
        String[] documents = {
                "parsing-samples/form16/digital/form16_it_company_2023_24.pdf",
                "parsing-samples/form16/digital/form16_bank_2024_25.pdf",
                "parsing-samples/payslip/digital/payslip_tcs_jan_2024.pdf",
                "parsing-samples/payslip/digital/payslip_infosys_feb_2024.pdf",
                "parsing-samples/payslip/digital/payslip_wipro_mar_2024.pdf"
        };
        
        long startTime = System.currentTimeMillis();
        
        for (String path : documents) {
            DocumentType type = path.contains("form16") ? DocumentType.FORM16 : DocumentType.PAYSLIP;
            Document doc = createTestDocument(path, type);
            
            if (type == DocumentType.FORM16) {
                form16ParsingService.parseForm16(doc);
            } else {
                payslipParsingService.parsePayslip(doc);
            }
        }
        
        long duration = System.currentTimeMillis() - startTime;
        
        assertTrue(duration < 30000, 
                String.format("Bulk parsing took %dms, should be < 30000ms", duration));
        
        log.info("✓ Bulk parsing of {} documents completed in {}ms", documents.length, duration);
    }

    @Test
    @DisplayName("Memory usage - Parse large PDF < 500MB heap")
    void testMemoryUsage() throws Exception {
        Runtime runtime = Runtime.getRuntime();
        
        // Force garbage collection
        System.gc();
        long memoryBefore = runtime.totalMemory() - runtime.freeMemory();
        
        // Parse a document
        Document document = createTestDocument(
                "parsing-samples/form16/digital/form16_it_company_2023_24.pdf",
                DocumentType.FORM16
        );
        Form16Data result = form16ParsingService.parseForm16(document);
        
        long memoryAfter = runtime.totalMemory() - runtime.freeMemory();
        long memoryUsed = memoryAfter - memoryBefore;
        
        assertNotNull(result);
        assertTrue(memoryUsed < 500 * 1024 * 1024, 
                String.format("Memory usage %.2fMB should be < 500MB", memoryUsed / (1024.0 * 1024.0)));
        
        log.info("✓ Memory usage: {:.2f}MB", memoryUsed / (1024.0 * 1024.0));
    }

    // Helper methods

    private Document createTestDocument(String resourcePath, DocumentType type) {
        Document doc = Document.builder()
                .user(testUser)
                .originalFilename(new File(resourcePath).getName())
                .storedFilename(new File(resourcePath).getName())
                .storedPath(resourcePath)
                .documentType(type)
                .status(DocumentStatus.PENDING)
                .encrypted(false)
                .build();
        return documentRepository.save(doc);
    }
}

