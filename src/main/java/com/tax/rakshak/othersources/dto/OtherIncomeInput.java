package com.tax.rakshak.othersources.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Other miscellaneous income sources
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OtherIncomeInput {

    // Dividends (taxable post-2020, no DDT)
    private List<DividendEntry> dividends;
    
    // Gifts (taxable if >₹50,000 from non-relatives)
    private List<GiftEntry> gifts;
    
    // Family pension
    private BigDecimal familyPension;
    
    // Director remuneration
    private BigDecimal directorFees;
    
    // Agricultural income (exempt but affects tax rate)
    private BigDecimal agriculturalIncome;
    
    // Any other income
    private List<MiscellaneousEntry> miscellaneous;
    
    /**
     * Dividend entry
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DividendEntry {
        private String companyName;
        private DividendType dividendType;
        private BigDecimal dividendAmount;
        private BigDecimal tdsDeducted;        // TDS u/s 194
        
        public enum DividendType {
            EQUITY_DIVIDEND("Equity Dividend"),
            MUTUAL_FUND("Mutual Fund Dividend"),
            PREFERENCE_DIVIDEND("Preference Dividend");

            private final String description;

            DividendType(String description) {
                this.description = description;
            }

            public String getDescription() {
                return description;
            }
        }
    }
    
    /**
     * Gift entry
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GiftEntry {
        private String donorName;
        private String relationshipWithDonor;  // Relative or not
        private GiftType giftType;
        private BigDecimal giftValue;
        private Boolean isFromRelative;        // Exempt if true
        
        public enum GiftType {
            CASH("Cash Gift"),
            IMMOVABLE_PROPERTY("Immovable Property"),
            MOVABLE_PROPERTY("Movable Property/Jewelry"),
            SHARES_SECURITIES("Shares/Securities");

            private final String description;

            GiftType(String description) {
                this.description = description;
            }

            public String getDescription() {
                return description;
            }
        }
    }
    
    /**
     * Miscellaneous income entry
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MiscellaneousEntry {
        private String description;
        private BigDecimal amount;
        private BigDecimal tdsDeducted;
    }
}

