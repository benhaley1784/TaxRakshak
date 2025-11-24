package com.tax.rakshak.esop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * ESOP/RSU Grant details
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ESOPGrant {

    private String grantId;
    private String company;
    private String companyCountry;        // US, India, etc.
    
    private GrantType grantType;
    private LocalDate grantDate;
    private Integer totalUnits;
    private BigDecimal grantPrice;        // Exercise price (for options), zero for RSUs
    
    // Vesting schedule
    private String vestingSchedule;       // e.g., "4 years, 1 year cliff"
    
    public enum GrantType {
        RSU("Restricted Stock Units"),
        ESOP("Employee Stock Option Plan"),
        SAR("Stock Appreciation Rights"),
        PHANTOM("Phantom Stock");

        private final String description;

        GrantType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}

