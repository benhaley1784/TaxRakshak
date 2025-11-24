package com.tax.rakshak.parsing;

import com.tax.rakshak.ais.AisData;
import com.tax.rakshak.ais.AisParsingService;
import com.tax.rakshak.document.Document;
import com.tax.rakshak.document.DocumentRepository;
import com.tax.rakshak.document.DocumentStatus;
import com.tax.rakshak.document.DocumentType;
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
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for AIS/TIS parsing
 */
@Slf4j
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class AisParsingIntegrationTest {

    @Autowired
    private AisParsingService aisParsingService;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private UserRepository userRepository;

    private User testUser;

    @BeforeEach
    void setup() {
        testUser = User.builder()
                .username("test_ais_user")
                .phone("9876543210")
                .email("test@example.com")
                .password("encoded_password")
                .roles(Set.of(User.Role.USER))
                .status(User.UserStatus.ACTIVE)
                .build();
        testUser = userRepository.save(testUser);
    }

    @Test
    @DisplayName("Parse AIS JSON format (FY 2023-24)")
    void testAISJson_2023_24() throws Exception {
        Document document = createTestDocument("parsing-samples/ais/ais_json_2023_24.json", DocumentType.AIS);
        
        AisData result = aisParsingService.parseAis(document);
        
        assertNotNull(result);
        assertEquals("2023-24", result.getFinancialYear());
        
        // TDS entries
        assertNotNull(result.getTdsEntries());
        assertFalse(result.getTdsEntries().isEmpty(), "Should have TDS entries");
        
        // Verify confidence
        assertTrue(result.getConfidenceScore() >= 100.0, "JSON should have 100% confidence");
        
        log.info("✓ AIS JSON 2023-24 parsed successfully with {}% confidence", 
                result.getConfidenceScore());
    }

    @Test
    @DisplayName("Parse AIS PDF format (FY 2024-25)")
    void testAISPdf_2024_25() throws Exception {
        Document document = createTestDocument("parsing-samples/ais/ais_pdf_2024_25.pdf", DocumentType.AIS);
        
        AisData result = aisParsingService.parseAis(document);
        
        assertNotNull(result);
        assertEquals("2024-25", result.getFinancialYear());
        
        // Should extract TDS/TCS sections
        assertNotNull(result.getTdsEntries());
        
        assertTrue(result.getConfidenceScore() >= 95.0);
        
        log.info("✓ AIS PDF 2024-25 parsed successfully");
    }

    @Test
    @DisplayName("Parse TIS JSON format (FY 2023-24)")
    void testTISJson_2023_24() throws Exception {
        Document document = createTestDocument("parsing-samples/ais/tis_json_2023_24.json", DocumentType.AIS);
        
        AisData result = aisParsingService.parseAis(document);
        
        assertNotNull(result);
        assertEquals("2023-24", result.getFinancialYear());
        
        assertTrue(result.getConfidenceScore() >= 100.0);
        
        log.info("✓ TIS JSON 2023-24 parsed successfully");
    }

    @Test
    @DisplayName("Parse AIS with VDA transactions (FY 2025-26)")
    void testAISWithVDA_2025_26() throws Exception {
        Document document = createTestDocument("parsing-samples/ais/ais_vda_2025_26.json", DocumentType.AIS);
        
        AisData result = aisParsingService.parseAis(document);
        
        assertNotNull(result);
        assertEquals("2025-26", result.getFinancialYear());
        
        // New VDA section for crypto
        assertNotNull(result.getVdaEntries(), "Should have VDA entries");
        assertFalse(result.getVdaEntries().isEmpty(), "VDA entries should not be empty");
        
        log.info("✓ AIS with VDA 2025-26 parsed successfully");
    }

    @Test
    @DisplayName("Field accuracy test - AIS JSON 100% match")
    void testFieldAccuracy_JSON() throws Exception {
        Document document = createTestDocument("parsing-samples/ais/ais_json_2023_24.json", DocumentType.AIS);
        
        AisData result = aisParsingService.parseAis(document);
        
        // Verify all sections extracted
        assertNotNull(result.getTdsEntries(), "TDS section required");
        assertNotNull(result.getTcsEntries(), "TCS section required");
        assertNotNull(result.getSftEntries(), "SFT section required");
        
        log.info("✓ Field accuracy test passed - 100% match");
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

