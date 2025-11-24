package com.tax.rakshak.itportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Pre-fill data from IT portal
 * Includes Form 26AS, AIS, TIS data
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreFillDataResponse {

    private String pan;
    private String assessmentYear;
    private String financialYear;
    
    // Form 26AS data
    private Form26ASData form26AS;
    
    // AIS/TIS data
    private AISData aisData;
    
    // Personal details
    private PersonalDetails personalDetails;
    
    /**
     * Form 26AS (TDS statement)
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Form26ASData {
        private List<TDSEntry> salaryTDS;
        private List<TDSEntry> otherTDS;
        private List<TCSEntry> tcsEntries;
        private BigDecimal totalTDS;
        private BigDecimal totalTCS;
        
        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class TDSEntry {
            private String deductorName;
            private String deductorTAN;
            private String section;         // 192, 194J, etc.
            private BigDecimal amountPaid;
            private BigDecimal tdsDeducted;
            private String quarter;
        }
        
        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class TCSEntry {
            private String collectorName;
            private String collectorTAN;
            private String section;         // 206C
            private BigDecimal amountCollected;
            private BigDecimal tcsCollected;
            private String quarter;
        }
    }
    
    /**
     * AIS/TIS data
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AISData {
        private List<SalaryInfo> salaryInfo;
        private List<InterestInfo> interestInfo;
        private List<DividendInfo> dividendInfo;
        private List<CapitalGainsInfo> capitalGains;
        private Map<String, Object> otherIncome;
        
        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class SalaryInfo {
            private String employerName;
            private String employerTAN;
            private BigDecimal grossSalary;
            private BigDecimal exemptAllowances;
            private BigDecimal standardDeduction;
            private BigDecimal professionalTax;
        }
        
        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class InterestInfo {
            private String bankName;
            private String accountType;
            private BigDecimal interestAmount;
            private BigDecimal tdsDeducted;
        }
        
        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class DividendInfo {
            private String companyName;
            private BigDecimal dividendAmount;
            private BigDecimal tdsDeducted;
        }
        
        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class CapitalGainsInfo {
            private String brokerName;
            private String assetType;
            private BigDecimal saleValue;
            private BigDecimal purchaseValue;
            private BigDecimal capitalGain;
        }
    }
    
    /**
     * Personal details
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PersonalDetails {
        private String name;
        private String dateOfBirth;
        private String email;
        private String mobile;
        private String address;
        private String aadhaar;         // Masked
    }
}

