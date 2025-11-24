package com.tax.rakshak.esop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Sale/Buyback event - Second taxable event
 * Taxed as capital gains
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaleEvent {

    private String grantId;
    private String company;
    
    private LocalDate saleDate;
    private Integer soldUnits;
    
    private SaleType saleType;
    private BigDecimal salePricePerShare;
    private String saleCurrency;
    private BigDecimal salePriceInINR;
    private BigDecimal exchangeRate;
    
    // Costs
    private BigDecimal brokerageFees;
    private BigDecimal otherCharges;
    
    // Tax withheld
    private BigDecimal foreignTaxOnSale;
    private String foreignTaxCountry;
    
    public enum SaleType {
        OPEN_MARKET("Open Market Sale"),
        BUYBACK("Company Buyback"),
        TENDER_OFFER("Tender Offer"),
        MERGER("Merger/Acquisition");

        private final String description;

        SaleType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}

