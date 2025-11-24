package com.tax.rakshak.othersources.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Rental income (Income from House Property)
 * Note: Though technically under "House Property" head, included here for completeness
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RentalIncomeInput {

    private List<PropertyRental> properties;
    
    /**
     * Single property rental details
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PropertyRental {
        private String propertyAddress;
        private PropertyType propertyType;
        
        // Income
        private BigDecimal annualRent;
        private BigDecimal unrecoverableRent;  // Rent not received
        
        // Deductions
        private BigDecimal municipalTaxesPaid;
        private BigDecimal standardDeduction;  // 30% of Net Annual Value
        private BigDecimal interestOnHomeLoan; // Section 24(b)
        
        // Co-ownership
        private Integer totalOwners;
        private BigDecimal ownershipPercentage; // Your share (e.g., 50.0 for 50%)
        
        // Let out details
        private Integer vacantMonths;          // Months property was vacant
        private Boolean isSelfOccupied;        // If yes, rental income = 0
        private Boolean isDeemedLetOut;        // More than 2 self-occupied properties
        
        public enum PropertyType {
            RESIDENTIAL("Residential"),
            COMMERCIAL("Commercial"),
            MIXED("Mixed Use"),
            VACANT_LAND("Vacant Land");

            private final String description;

            PropertyType(String description) {
                this.description = description;
            }

            public String getDescription() {
                return description;
            }
        }
    }
}

