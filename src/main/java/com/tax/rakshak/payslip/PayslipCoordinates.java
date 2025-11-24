package com.tax.rakshak.payslip;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.awt.geom.Rectangle2D;

/**
 * Class to store coordinate-based extraction rules for different payslip templates
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayslipCoordinates {
    
    private PayslipTemplate template;
    
    // Page layout info
    private int pageNumber; // 0-indexed
    private Rectangle2D basicSalaryRegion;
    private Rectangle2D hraRegion;
    private Rectangle2D specialAllowanceRegion;
    private Rectangle2D grossEarningsRegion;
    private Rectangle2D pfRegion;
    private Rectangle2D professionalTaxRegion;
    private Rectangle2D tdsRegion;
    private Rectangle2D totalDeductionsRegion;
    private Rectangle2D netPayRegion;
    
    // Employee info regions
    private Rectangle2D employeeIdRegion;
    private Rectangle2D employeeNameRegion;
    private Rectangle2D panRegion;
    private Rectangle2D designationRegion;
    private Rectangle2D monthYearRegion;
    
    /**
     * Get coordinates for a specific company template
     */
    public static PayslipCoordinates getCoordinatesForTemplate(PayslipTemplate template) {
        switch (template) {
            case TCS:
                return getTCSCoordinates();
            case INFOSYS:
                return getInfosysCoordinates();
            case WIPRO:
                return getWiproCoordinates();
            case COGNIZANT:
                return getCognizantCoordinates();
            case GOOGLE_INDIA:
                return getGoogleIndiaCoordinates();
            case MICROSOFT_INDIA:
                return getMicrosoftIndiaCoordinates();
            case AMAZON_INDIA:
                return getAmazonIndiaCoordinates();
            default:
                return getStandardCoordinates();
        }
    }
    
    // Template-specific coordinate configurations
    
    private static PayslipCoordinates getTCSCoordinates() {
        return PayslipCoordinates.builder()
                .template(PayslipTemplate.TCS)
                .pageNumber(0)
                // TCS typically has earnings on left, deductions on right
                .basicSalaryRegion(new Rectangle2D.Double(50, 200, 200, 20))
                .hraRegion(new Rectangle2D.Double(50, 220, 200, 20))
                .specialAllowanceRegion(new Rectangle2D.Double(50, 240, 200, 20))
                .grossEarningsRegion(new Rectangle2D.Double(50, 300, 200, 20))
                .pfRegion(new Rectangle2D.Double(350, 200, 200, 20))
                .professionalTaxRegion(new Rectangle2D.Double(350, 220, 200, 20))
                .tdsRegion(new Rectangle2D.Double(350, 240, 200, 20))
                .netPayRegion(new Rectangle2D.Double(50, 400, 200, 30))
                .build();
    }
    
    private static PayslipCoordinates getInfosysCoordinates() {
        return PayslipCoordinates.builder()
                .template(PayslipTemplate.INFOSYS)
                .pageNumber(0)
                // Infosys has a unique table-based layout
                .basicSalaryRegion(new Rectangle2D.Double(60, 180, 180, 20))
                .hraRegion(new Rectangle2D.Double(60, 200, 180, 20))
                .specialAllowanceRegion(new Rectangle2D.Double(60, 220, 180, 20))
                .grossEarningsRegion(new Rectangle2D.Double(60, 280, 180, 20))
                .pfRegion(new Rectangle2D.Double(340, 180, 180, 20))
                .professionalTaxRegion(new Rectangle2D.Double(340, 200, 180, 20))
                .tdsRegion(new Rectangle2D.Double(340, 220, 180, 20))
                .netPayRegion(new Rectangle2D.Double(60, 380, 180, 25))
                .build();
    }
    
    private static PayslipCoordinates getWiproCoordinates() {
        return PayslipCoordinates.builder()
                .template(PayslipTemplate.WIPRO)
                .pageNumber(0)
                .basicSalaryRegion(new Rectangle2D.Double(55, 190, 190, 20))
                .hraRegion(new Rectangle2D.Double(55, 210, 190, 20))
                .specialAllowanceRegion(new Rectangle2D.Double(55, 230, 190, 20))
                .grossEarningsRegion(new Rectangle2D.Double(55, 290, 190, 20))
                .pfRegion(new Rectangle2D.Double(345, 190, 190, 20))
                .professionalTaxRegion(new Rectangle2D.Double(345, 210, 190, 20))
                .tdsRegion(new Rectangle2D.Double(345, 230, 190, 20))
                .netPayRegion(new Rectangle2D.Double(55, 390, 190, 25))
                .build();
    }
    
    private static PayslipCoordinates getCognizantCoordinates() {
        return PayslipCoordinates.builder()
                .template(PayslipTemplate.COGNIZANT)
                .pageNumber(0)
                .basicSalaryRegion(new Rectangle2D.Double(50, 210, 200, 18))
                .hraRegion(new Rectangle2D.Double(50, 228, 200, 18))
                .specialAllowanceRegion(new Rectangle2D.Double(50, 246, 200, 18))
                .grossEarningsRegion(new Rectangle2D.Double(50, 310, 200, 20))
                .pfRegion(new Rectangle2D.Double(350, 210, 200, 18))
                .professionalTaxRegion(new Rectangle2D.Double(350, 228, 200, 18))
                .tdsRegion(new Rectangle2D.Double(350, 246, 200, 18))
                .netPayRegion(new Rectangle2D.Double(50, 410, 200, 28))
                .build();
    }
    
    private static PayslipCoordinates getGoogleIndiaCoordinates() {
        return PayslipCoordinates.builder()
                .template(PayslipTemplate.GOOGLE_INDIA)
                .pageNumber(0)
                // Google typically has clean, modern layout
                .basicSalaryRegion(new Rectangle2D.Double(70, 220, 180, 22))
                .hraRegion(new Rectangle2D.Double(70, 242, 180, 22))
                .specialAllowanceRegion(new Rectangle2D.Double(70, 264, 180, 22))
                .grossEarningsRegion(new Rectangle2D.Double(70, 320, 180, 25))
                .pfRegion(new Rectangle2D.Double(360, 220, 180, 22))
                .professionalTaxRegion(new Rectangle2D.Double(360, 242, 180, 22))
                .tdsRegion(new Rectangle2D.Double(360, 264, 180, 22))
                .netPayRegion(new Rectangle2D.Double(70, 420, 180, 30))
                .build();
    }
    
    private static PayslipCoordinates getMicrosoftIndiaCoordinates() {
        return PayslipCoordinates.builder()
                .template(PayslipTemplate.MICROSOFT_INDIA)
                .pageNumber(0)
                .basicSalaryRegion(new Rectangle2D.Double(65, 205, 185, 20))
                .hraRegion(new Rectangle2D.Double(65, 225, 185, 20))
                .specialAllowanceRegion(new Rectangle2D.Double(65, 245, 185, 20))
                .grossEarningsRegion(new Rectangle2D.Double(65, 305, 185, 22))
                .pfRegion(new Rectangle2D.Double(355, 205, 185, 20))
                .professionalTaxRegion(new Rectangle2D.Double(355, 225, 185, 20))
                .tdsRegion(new Rectangle2D.Double(355, 245, 185, 20))
                .netPayRegion(new Rectangle2D.Double(65, 405, 185, 28))
                .build();
    }
    
    private static PayslipCoordinates getAmazonIndiaCoordinates() {
        return PayslipCoordinates.builder()
                .template(PayslipTemplate.AMAZON_INDIA)
                .pageNumber(0)
                .basicSalaryRegion(new Rectangle2D.Double(60, 195, 190, 21))
                .hraRegion(new Rectangle2D.Double(60, 216, 190, 21))
                .specialAllowanceRegion(new Rectangle2D.Double(60, 237, 190, 21))
                .grossEarningsRegion(new Rectangle2D.Double(60, 300, 190, 23))
                .pfRegion(new Rectangle2D.Double(350, 195, 190, 21))
                .professionalTaxRegion(new Rectangle2D.Double(350, 216, 190, 21))
                .tdsRegion(new Rectangle2D.Double(350, 237, 190, 21))
                .netPayRegion(new Rectangle2D.Double(60, 400, 190, 27))
                .build();
    }
    
    private static PayslipCoordinates getStandardCoordinates() {
        return PayslipCoordinates.builder()
                .template(PayslipTemplate.STANDARD_INDIAN)
                .pageNumber(0)
                // Generic coordinates for unknown formats
                .basicSalaryRegion(new Rectangle2D.Double(50, 200, 200, 20))
                .hraRegion(new Rectangle2D.Double(50, 220, 200, 20))
                .specialAllowanceRegion(new Rectangle2D.Double(50, 240, 200, 20))
                .grossEarningsRegion(new Rectangle2D.Double(50, 300, 200, 20))
                .pfRegion(new Rectangle2D.Double(350, 200, 200, 20))
                .professionalTaxRegion(new Rectangle2D.Double(350, 220, 200, 20))
                .tdsRegion(new Rectangle2D.Double(350, 240, 200, 20))
                .netPayRegion(new Rectangle2D.Double(50, 400, 200, 30))
                .build();
    }
}

