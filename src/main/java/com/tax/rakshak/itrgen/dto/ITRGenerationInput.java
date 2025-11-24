package com.tax.rakshak.itrgen.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Complete input for ITR generation
 * Aggregates data from all services
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ITRGenerationInput {

    // Meta
    private String assessmentYear;      // 2025-26, 2026-27
    private String financialYear;       // 2024-25, 2025-26
    private ITRType itrType;            // ITR1, ITR2, ITR3, ITR4
    private FilingType filingType;      // ORIGINAL, REVISED, BELATED, UPDATED
    
    // For revised/belated/updated returns
    private String originalAckNumber;   // Original acknowledgement number
    private String originalFilingDate;  // Original filing date (DD-MM-YYYY)
    private String revisionReason;      // Reason for revision/update
    
    // Personal details
    private PersonalInfo personalInfo;
    
    // Income from Salary
    private SalaryIncome salaryIncome;
    
    // Income from House Property
    private List<HousePropertyIncome> housePropertyIncome;
    
    // Business/Professional income
    private BusinessIncome businessIncome;
    
    // Capital Gains
    private CapitalGainsIncome capitalGains;
    
    // VDA (Crypto)
    private VDAIncome vdaIncome;
    
    // ESOP/RSU
    private ESOPIncome esopIncome;
    
    // Other Sources
    private OtherSourcesIncome otherSources;
    
    // Deductions
    private DeductionsChapterVIA deductions;
    
    // Tax paid
    private TaxesPaid taxesPaid;
    
    // Bank accounts
    private List<BankAccount> bankAccounts;
    
    public enum ITRType {
        ITR1("For individuals with salary, one house property, other sources <50L"),
        ITR2("For individuals/HUF not having business income"),
        ITR3("For individuals/HUF having business/professional income"),
        ITR4("For presumptive income from business/profession");

        private final String description;
        ITRType(String description) { this.description = description; }
        public String getDescription() { return description; }
    }
    
    public enum FilingType {
        ORIGINAL("11", "139(1)", "Original Return"),
        REVISED("12", "139(5)", "Revised Return - Within time limit"),
        BELATED("17", "139(4)", "Belated Return - Filed after due date"),
        UPDATED("18", "139(8A)", "Updated Return - Within 24 months from end of AY");

        private final String returnFileSec;  // For ITR JSON
        private final String section;
        private final String description;

        FilingType(String returnFileSec, String section, String description) {
            this.returnFileSec = returnFileSec;
            this.section = section;
            this.description = description;
        }

        public String getReturnFileSec() {
            return returnFileSec;
        }

        public String getSection() {
            return section;
        }

        public String getDescription() {
            return description;
        }
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PersonalInfo {
        private String pan;
        private String aadhaar;
        private String name;
        private String dateOfBirth;
        private String gender;           // M, F, T
        private String status;           // Individual, HUF
        private String residentialStatus; // ROR, RNOR, NR
        private String email;
        private String mobile;
        private String flatNo;
        private String buildingName;
        private String roadStreet;
        private String area;
        private String city;
        private String state;
        private String pincode;
        private String country;
        private String employer;         // Employer category
        private Boolean isSeniorCitizen;
        private Boolean isSuperSeniorCitizen;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SalaryIncome {
        private BigDecimal grossSalary;
        private BigDecimal exemptAllowances;
        private BigDecimal standardDeduction;
        private BigDecimal professionalTax;
        private BigDecimal entertainmentAllowance;
        private BigDecimal netSalary;
        private BigDecimal salaryTDS;
        private String employerName;
        private String employerTAN;
        private String employerAddress;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HousePropertyIncome {
        private String address;
        private String pincode;
        private BigDecimal annualRent;
        private BigDecimal municipalTax;
        private BigDecimal standardDeduction;
        private BigDecimal interestOnLoan;
        private BigDecimal netIncome;
        private Boolean isLetOut;
        private BigDecimal ownershipPercentage;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BusinessIncome {
        private String natureOfBusiness;
        private String businessCode;
        private BigDecimal turnover;
        private BigDecimal grossProfit;
        private BigDecimal expenses;
        private BigDecimal depreciation;
        private BigDecimal netProfit;
        private Boolean presumptive;     // 44AD/44ADA/44AE
        private BigDecimal presumptiveIncome;
        private String presumptiveSection;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CapitalGainsIncome {
        private BigDecimal shortTermCG15;    // Listed equity @ 15%
        private BigDecimal shortTermCGNormal; // Other @ slab
        private BigDecimal longTermCG10;      // Equity > 1L @ 10%
        private BigDecimal longTermCG12_5;    // Equity @ 12.5%
        private BigDecimal longTermCG20;      // With indexation @ 20%
        private BigDecimal sttPaid;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VDAIncome {
        private BigDecimal vdaGains;
        private BigDecimal vdaExpenses;
        private BigDecimal netVdaIncome;
        private BigDecimal tdsPaid;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ESOPIncome {
        private BigDecimal perquisiteValue;
        private BigDecimal capitalGainsSTCG;
        private BigDecimal capitalGainsLTCG;
        private BigDecimal foreignTaxPaid;
        private String foreignCountry;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OtherSourcesIncome {
        private BigDecimal interestIncome;
        private BigDecimal dividendIncome;
        private BigDecimal familyPension;
        private BigDecimal lotteryWinnings;
        private BigDecimal otherIncome;
        private BigDecimal netOtherSources;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeductionsChapterVIA {
        private BigDecimal section80C;
        private BigDecimal section80CCC;
        private BigDecimal section80CCD1;
        private BigDecimal section80CCD1B;
        private BigDecimal section80CCD2;
        private BigDecimal section80D;
        private BigDecimal section80DD;
        private BigDecimal section80DDB;
        private BigDecimal section80E;
        private BigDecimal section80G;
        private BigDecimal section80GG;
        private BigDecimal section80TTA;
        private BigDecimal section80TTB;
        private BigDecimal section80U;
        private BigDecimal totalChapterVIA;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TaxesPaid {
        private BigDecimal advanceTax;
        private BigDecimal selfAssessmentTax;
        private BigDecimal tdsOnSalary;
        private BigDecimal tdsOther;
        private BigDecimal tcs;
        private BigDecimal totalTaxPaid;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BankAccount {
        private String ifsc;
        private String accountNumber;
        private String accountType;      // Savings, Current
        private String bankName;
    }
}

