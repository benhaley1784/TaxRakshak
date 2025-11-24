package com.tax.rakshak.ais;

import com.tax.rakshak.document.Document;

/**
 * Interface for AIS/TIS parsing service
 */
public interface AisParsingService {

    /**
     * Parse AIS/TIS from document (JSON or PDF)
     * 
     * @param document Document entity containing the AIS file
     * @param username Username of the owner
     * @return Parsed AIS data with all sections
     * @throws Exception if parsing fails
     */
    AisData parseAis(Document document, String username) throws Exception;

    /**
     * Parse AIS from JSON file (downloaded from IT portal)
     * 
     * @param jsonContent JSON content as string
     * @param username Username of the owner
     * @return Parsed AIS data
     * @throws Exception if parsing fails
     */
    AisData parseAisJson(String jsonContent, String username) throws Exception;

    /**
     * Parse AIS from PDF file
     * 
     * @param pdfBytes PDF file bytes
     * @param username Username of the owner
     * @return Parsed AIS data
     * @throws Exception if parsing fails
     */
    AisData parseAisPdf(byte[] pdfBytes, String username) throws Exception;

    /**
     * Re-parse AIS (for failed or partial parsing)
     * 
     * @param aisId ID of existing AisData
     * @param username Username of the owner
     * @return Updated AIS data
     * @throws Exception if parsing fails
     */
    AisData reparseAis(Long aisId, String username) throws Exception;

    /**
     * Verify and correct parsed AIS data
     * 
     * @param aisId ID of AisData
     * @param username Username of the owner
     * @return AisData marked as verified
     * @throws Exception if verification fails
     */
    AisData verifyAisData(Long aisId, String username) throws Exception;
}

