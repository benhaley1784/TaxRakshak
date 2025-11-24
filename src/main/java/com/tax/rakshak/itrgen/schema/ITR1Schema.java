package com.tax.rakshak.itrgen.schema;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * ITR-1 (SAHAJ) Schema for AY 2025-26 & 2026-27
 * For individuals with:
 * - Salary/Pension income
 * - One house property
 * - Other sources income < ₹50L
 * - Agricultural income ≤ ₹5,000
 * - Total income ≤ ₹50L
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ITR1Schema {

    @JsonProperty("ITR")
    private ITR itr;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ITR {
        
        @JsonProperty("ITR1")
        private ITR1 itr1;
        
        @JsonProperty("FormName")
        private String formName = "ITR-1";
        
        @JsonProperty("Description")
        private String description = "For Individuals having Income from Salaries, one house property, other sources and having total income upto Rs.50 lakh";
        
        @JsonProperty("AssessmentYear")
        private String assessmentYear;
        
        @JsonProperty("SchemaVer")
        private String schemaVer = "Ver1.0";
        
        @JsonProperty("FormVer")
        private String formVer = "Ver1.0";
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ITR1 {
        
        @JsonProperty("CreationInfo")
        private CreationInfo creationInfo;
        
        @JsonProperty("PartA_GEN1")
        private PartA_GEN1 partA_GEN1;
        
        @JsonProperty("FilingStatus")
        private FilingStatus filingStatus;
        
        @JsonProperty("ITR1_IncomeDeductions")
        private ITR1_IncomeDeductions incomeDeductions;
        
        @JsonProperty("ITR1_TaxComputation")
        private ITR1_TaxComputation taxComputation;
        
        @JsonProperty("TaxPaid")
        private TaxPaid taxPaid;
        
        @JsonProperty("Refund")
        private Refund refund;
        
        @JsonProperty("Schedule80G")
        private Schedule80G schedule80G;
        
        @JsonProperty("Verification")
        private Verification verification;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreationInfo {
        @JsonProperty("SWVersionNo")
        private String swVersionNo = "1.0";
        
        @JsonProperty("SWCreatedBy")
        private String swCreatedBy = "TaxRakshak";
        
        @JsonProperty("JSONCreatedDate")
        private String jsonCreatedDate;
        
        @JsonProperty("JSONCreatedBy")
        private String jsonCreatedBy = "TaxRakshak Platform";
        
        @JsonProperty("IntermediaryCity")
        private String intermediaryCity;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PartA_GEN1 {
        @JsonProperty("PersonalInfo")
        private PersonalInfo personalInfo;
        
        @JsonProperty("FilingOnDeath")
        private String filingOnDeath = "N";
        
        @JsonProperty("Address")
        private Address address;
        
        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class PersonalInfo {
            @JsonProperty("PAN")
            private String pan;
            
            @JsonProperty("AadhaarCardNo")
            private String aadhaarCardNo;
            
            @JsonProperty("AadhaarEnrolNo")
            private String aadhaarEnrolNo;
            
            @JsonProperty("AssesseeNameAsPerPAN")
            private FullName assesseeNameAsPerPAN;
            
            @JsonProperty("DOB")
            private String dob;
            
            @JsonProperty("Sex")
            private String sex;              // M, F, T
            
            @JsonProperty("Status")
            private String status = "01";    // 01 - Individual
            
            @JsonProperty("ResidenceType")
            private String residenceType;    // ROR, RNOR, NR
            
            @JsonProperty("EmployerCategory")
            private String employerCategory; // CGOV, SGOV, PSU, PE, OTH, NA
        }
        
        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class FullName {
            @JsonProperty("FirstName")
            private String firstName;
            
            @JsonProperty("MiddleName")
            private String middleName;
            
            @JsonProperty("SurNameOrOrgName")
            private String surNameOrOrgName;
        }
        
        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Address {
            @JsonProperty("ResidenceNo")
            private String residenceNo;
            
            @JsonProperty("RoadOrStreet")
            private String roadOrStreet;
            
            @JsonProperty("AreaOrLocality")
            private String areaOrLocality;
            
            @JsonProperty("CityOrTownOrDistrict")
            private String cityOrTownOrDistrict;
            
            @JsonProperty("StateCode")
            private String stateCode;
            
            @JsonProperty("CountryCode")
            private String countryCode = "91";
            
            @JsonProperty("PinCode")
            private String pinCode;
            
            @JsonProperty("Phone")
            private Phone phone;
            
            @JsonProperty("EmailAddress")
            private String emailAddress;
            
            @Data
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            public static class Phone {
                @JsonProperty("STDcode")
                private String stdCode;
                
                @JsonProperty("PhoneNo")
                private String phoneNo;
                
                @JsonProperty("MobileNo")
                private String mobileNo;
            }
        }
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FilingStatus {
        @JsonProperty("ReturnFileSec")
        private String returnFileSec = "11";  // 11 - 139(1), 17 - 139(4), 12 - 139(5)
        
        @JsonProperty("SeventhProviso139")
        private String seventhProviso139 = "N";
        
        @JsonProperty("OrigRetFiledFlg")
        private String origRetFiledFlg;
        
        @JsonProperty("OrigAckNo")
        private String origAckNo;
        
        @JsonProperty("OrigFilingDate")
        private String origFilingDate;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ITR1_IncomeDeductions {
        @JsonProperty("Salary")
        private BigDecimal salary;
        
        @JsonProperty("HouseProperty")
        private BigDecimal houseProperty;
        
        @JsonProperty("CapitalGain")
        private BigDecimal capitalGain;
        
        @JsonProperty("OtherSourcesExcludingLottery")
        private BigDecimal otherSourcesExcludingLottery;
        
        @JsonProperty("GrossTotalIncome")
        private BigDecimal grossTotalIncome;
        
        @JsonProperty("UsrDeductUndChapVIA")
        private UsrDeductUndChapVIA usrDeductUndChapVIA;
        
        @JsonProperty("TotalIncome")
        private BigDecimal totalIncome;
        
        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class UsrDeductUndChapVIA {
            @JsonProperty("Section80C")
            private BigDecimal section80C;
            
            @JsonProperty("Section80CCC")
            private BigDecimal section80CCC;
            
            @JsonProperty("Section80CCDEmployeeOrSE")
            private BigDecimal section80CCDEmployeeOrSE;
            
            @JsonProperty("Section80CCD1B")
            private BigDecimal section80CCD1B;
            
            @JsonProperty("Section80CCDEmployer")
            private BigDecimal section80CCDEmployer;
            
            @JsonProperty("Section80D")
            private BigDecimal section80D;
            
            @JsonProperty("Section80DD")
            private BigDecimal section80DD;
            
            @JsonProperty("Section80DDB")
            private BigDecimal section80DDB;
            
            @JsonProperty("Section80E")
            private BigDecimal section80E;
            
            @JsonProperty("Section80EE")
            private BigDecimal section80EE;
            
            @JsonProperty("Section80EEA")
            private BigDecimal section80EEA;
            
            @JsonProperty("Section80EEB")
            private BigDecimal section80EEB;
            
            @JsonProperty("Section80G")
            private BigDecimal section80G;
            
            @JsonProperty("Section80GG")
            private BigDecimal section80GG;
            
            @JsonProperty("Section80GGA")
            private BigDecimal section80GGA;
            
            @JsonProperty("Section80GGC")
            private BigDecimal section80GGC;
            
            @JsonProperty("Section80U")
            private BigDecimal section80U;
            
            @JsonProperty("Section80TTA")
            private BigDecimal section80TTA;
            
            @JsonProperty("Section80TTB")
            private BigDecimal section80TTB;
            
            @JsonProperty("TotalChapVIADeductions")
            private BigDecimal totalChapVIADeductions;
        }
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ITR1_TaxComputation {
        @JsonProperty("TotalTaxPayable")
        private BigDecimal totalTaxPayable;
        
        @JsonProperty("Rebate87A")
        private BigDecimal rebate87A;
        
        @JsonProperty("TaxPayableOnRebate")
        private BigDecimal taxPayableOnRebate;
        
        @JsonProperty("EducationCess")
        private BigDecimal educationCess;
        
        @JsonProperty("TotalTaxAndCess")
        private BigDecimal totalTaxAndCess;
        
        @JsonProperty("Relief89")
        private BigDecimal relief89;
        
        @JsonProperty("NetTaxLiability")
        private BigDecimal netTaxLiability;
        
        @JsonProperty("IntrstPay234A")
        private BigDecimal intrstPay234A;
        
        @JsonProperty("IntrstPay234B")
        private BigDecimal intrstPay234B;
        
        @JsonProperty("IntrstPay234C")
        private BigDecimal intrstPay234C;
        
        @JsonProperty("TotIntrstPay")
        private BigDecimal totIntrstPay;
        
        @JsonProperty("AggregateLiab")
        private BigDecimal aggregateLiab;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TaxPaid {
        @JsonProperty("TaxesPaid")
        private TaxesPaid taxesPaid;
        
        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class TaxesPaid {
            @JsonProperty("AdvanceTax")
            private BigDecimal advanceTax;
            
            @JsonProperty("TDS")
            private BigDecimal tds;
            
            @JsonProperty("TCS")
            private BigDecimal tcs;
            
            @JsonProperty("SelfAssessmentTax")
            private BigDecimal selfAssessmentTax;
            
            @JsonProperty("TotalTaxesPaid")
            private BigDecimal totalTaxesPaid;
        }
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Refund {
        @JsonProperty("RefundDue")
        private BigDecimal refundDue;
        
        @JsonProperty("BankAccountDtls")
        private BankAccountDtls bankAccountDtls;
        
        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class BankAccountDtls {
            @JsonProperty("AddtnlBankDetails")
            private List<BankAccount> addtnlBankDetails;
            
            @Data
            @Builder
            @NoArgsConstructor
            @AllArgsConstructor
            public static class BankAccount {
                @JsonProperty("IFSCCode")
                private String ifscCode;
                
                @JsonProperty("BankName")
                private String bankName;
                
                @JsonProperty("BankAccountNo")
                private String bankAccountNo;
                
                @JsonProperty("AccountType")
                private String accountType;  // SB, CA, CC, OD
                
                @JsonProperty("UseForRefund")
                private String useForRefund = "true";
            }
        }
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Schedule80G {
        @JsonProperty("TotalDonationsUs80G")
        private BigDecimal totalDonationsUs80G;
        
        @JsonProperty("TotalEligibleDonationsUs80G")
        private BigDecimal totalEligibleDonationsUs80G;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Verification {
        @JsonProperty("Declaration")
        private Declaration declaration;
        
        @JsonProperty("Capacity")
        private String capacity = "S";    // S - Self
        
        @JsonProperty("Place")
        private String place;
        
        @JsonProperty("Date")
        private String date;
        
        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Declaration {
            @JsonProperty("AssesseeVerName")
            private String assesseeVerName;
            
            @JsonProperty("FatherName")
            private String fatherName;
            
            @JsonProperty("AssesseeVerPAN")
            private String assesseeVerPAN;
        }
    }
}

