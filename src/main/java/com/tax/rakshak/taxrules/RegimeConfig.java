package com.tax.rakshak.taxrules;

import com.tax.rakshak.regime.TaxRegime;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Tax Regime Configuration entity
 * Stores standard deduction, rebate, surcharge, cess, etc.
 */
@Entity
@Table(name = "regime_config", indexes = {
    @Index(name = "idx_regime_config_key", columnList = "regime, config_key, financial_year"),
    @Index(name = "idx_regime_config_active", columnList = "active")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegimeConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TaxRegime regime;

    @Column(name = "financial_year", nullable = false, length = 10)
    private String financialYear;  // e.g., "2024-25"

    @Column(name = "config_key", nullable = false, length = 50)
    private String configKey;  // e.g., "STANDARD_DEDUCTION", "REBATE_87A_LIMIT"

    @Column(name = "config_value", nullable = false, precision = 15, scale = 2)
    private BigDecimal configValue;

    @Column(name = "config_type", nullable = false, length = 20)
    private String configType;  // e.g., "AMOUNT", "PERCENTAGE", "LIMIT"

    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "description", length = 1000)
    private String description;
}

