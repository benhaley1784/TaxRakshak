package com.tax.rakshak.ais;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entity for Capital Gains entries in AIS
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ais_capital_gains")
@ToString(exclude = "aisData")
@EqualsAndHashCode(exclude = "aisData")
public class AisCapitalGains {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ais_data_id", nullable = false)
    private AisData aisData;

    @Column(name = "transaction_type", length = 50)
    @Enumerated(EnumType.STRING)
    private CapitalGainType transactionType;

    @Column(name = "asset_type", length = 50)
    @Enumerated(EnumType.STRING)
    private AssetType assetType;

    @Column(name = "buyer_seller_name", length = 255)
    private String buyerSellerName;

    @Column(name = "buyer_seller_pan", length = 20)
    private String buyerSellerPan;

    @Column(name = "transaction_date")
    private String transactionDate;

    @Column(name = "sale_value", precision = 15, scale = 2)
    private BigDecimal saleValue;

    @Column(name = "purchase_value", precision = 15, scale = 2)
    private BigDecimal purchaseValue;

    @Column(name = "capital_gain", precision = 15, scale = 2)
    private BigDecimal capitalGain;

    @Column(name = "is_stcg")
    private Boolean isStcg; // Short Term Capital Gain

    @Column(name = "is_ltcg")
    private Boolean isLtcg; // Long Term Capital Gain

    @Column(name = "remarks", length = 500)
    private String remarks;

    @Column(name = "is_disputed")
    @Builder.Default
    private Boolean isDisputed = false;
}

