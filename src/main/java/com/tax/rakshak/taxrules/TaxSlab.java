package com.tax.rakshak.taxrules;

import com.tax.rakshak.regime.TaxRegime;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Tax Slab entity for data-driven tax calculations
 * Supports both Old and New regime for multiple financial years
 */
@Entity
@Table(name = "tax_slabs", indexes = {
    @Index(name = "idx_tax_slab_regime_fy", columnList = "regime, financial_year"),
    @Index(name = "idx_tax_slab_active", columnList = "active")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaxSlab {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TaxRegime regime;

    @Column(name = "financial_year", nullable = false, length = 10)
    private String financialYear;  // e.g., "2024-25"

    @Column(name = "income_from", nullable = false, precision = 15, scale = 2)
    private BigDecimal incomeFrom;

    @Column(name = "income_to", nullable = false, precision = 15, scale = 2)
    private BigDecimal incomeTo;

    @Column(name = "tax_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal taxRate;  // e.g., 0.05 for 5%

    @Column(name = "slab_order", nullable = false)
    private Integer slabOrder;  // Order of slabs (1, 2, 3, etc.)

    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "description", length = 500)
    private String description;
}

