package com.tax.rakshak.ais;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entity for VDA (Virtual Digital Assets) entries in AIS
 * New section introduced in 2025-26 for cryptocurrency and NFT transactions
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ais_vda_entries")
@ToString(exclude = "aisData")
@EqualsAndHashCode(exclude = "aisData")
public class AisVdaEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ais_data_id", nullable = false)
    private AisData aisData;

    @Column(name = "exchange_name", length = 255)
    private String exchangeName;

    @Column(name = "exchange_pan", length = 20)
    private String exchangePan;

    @Column(name = "vda_type", length = 50)
    @Enumerated(EnumType.STRING)
    private VdaType vdaType;

    @Column(name = "transaction_type", length = 50)
    @Enumerated(EnumType.STRING)
    private VdaTransactionType transactionType;

    @Column(name = "transaction_date")
    private String transactionDate;

    @Column(name = "transaction_amount", precision = 15, scale = 2)
    private BigDecimal transactionAmount;

    @Column(name = "vda_quantity", precision = 18, scale = 8)
    private BigDecimal vdaQuantity;

    @Column(name = "vda_price_per_unit", precision = 15, scale = 2)
    private BigDecimal vdaPricePerUnit;

    @Column(name = "tds_deducted", precision = 15, scale = 2)
    private BigDecimal tdsDeducted; // 1% TDS under section 194S

    @Column(name = "gain_loss", precision = 15, scale = 2)
    private BigDecimal gainLoss;

    @Column(name = "remarks", length = 500)
    private String remarks;

    @Column(name = "is_disputed")
    @Builder.Default
    private Boolean isDisputed = false;
}

