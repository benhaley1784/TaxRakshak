package com.tax.rakshak.form16;

import com.tax.rakshak.document.Document;

/**
 * Interface for Form16 parsing service
 */
public interface Form16ParsingService {

    /**
     * Parse Form16 PDF and extract all fields
     * 
     * @param document Document entity containing the Form16 PDF
     * @param username Username of the owner
     * @return Parsed Form16 data with all extracted fields
     * @throws Exception if parsing fails
     */
    Form16Data parseForm16(Document document, String username) throws Exception;

    /**
     * Re-parse Form16 (for failed or partial parsing)
     * 
     * @param form16Id ID of existing Form16Data
     * @param username Username of the owner
     * @return Updated Form16 data
     * @throws Exception if parsing fails
     */
    Form16Data reparseForm16(Long form16Id, String username) throws Exception;

    /**
     * Verify and correct parsed Form16 data
     * 
     * @param form16Id ID of Form16Data
     * @param username Username of the owner
     * @return Form16Data marked as verified
     * @throws Exception if verification fails
     */
    Form16Data verifyForm16Data(Long form16Id, String username) throws Exception;
}

