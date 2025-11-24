package com.tax.rakshak.payslip;

import com.tax.rakshak.document.Document;

import java.util.List;

/**
 * Interface for Payslip parsing service
 */
public interface PayslipParsingService {

    /**
     * Parse payslip PDF and extract all monthly salary data
     * 
     * @param document Document entity containing the payslip PDF
     * @param username Username of the owner
     * @return List of parsed monthly salary slips
     * @throws Exception if parsing fails
     */
    List<MonthlySalarySlip> parsePayslip(Document document, String username) throws Exception;

    /**
     * Re-parse payslip (for failed or partial parsing)
     * 
     * @param salarySlipId ID of existing MonthlySalarySlip
     * @param username Username of the owner
     * @return Updated salary slip data
     * @throws Exception if parsing fails
     */
    MonthlySalarySlip reparsePayslip(Long salarySlipId, String username) throws Exception;

    /**
     * Verify and correct parsed payslip data
     * 
     * @param salarySlipId ID of MonthlySalarySlip
     * @param username Username of the owner
     * @return Salary slip marked as verified
     * @throws Exception if verification fails
     */
    MonthlySalarySlip verifyPayslipData(Long salarySlipId, String username) throws Exception;

    /**
     * Detect payslip template/format
     * 
     * @param pdfText Extracted text from PDF
     * @return Detected template
     */
    PayslipTemplate detectTemplate(String pdfText);
}

