package com.tax.rakshak.ais;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entity for Interest Income entries in AIS
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ais_interest_income")
@ToString(exclude = "aisData")
@EqualsAndHashCode(exclude = "aisData")
public class AisInterestIncome {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ais_data_id", nullable = false)
    private AisData aisData;

    @Column(name = "payer_name", length = 255)
    private String payerName;

    @Column(name = "payer_pan", length = 20)
    private String payerPan;

    @Column(name = "source_type", length = 50)
    @Enumerated(EnumType.STRING)
    private InterestSourceType sourceType;

    @Column(name = "interest_amount", precision = 15, scale = 2)
    private BigDecimal interestAmount;

    @Column(name = "tds_deducted", precision = 15, scale = 2)
    private BigDecimal tdsDeducted;

    @Column(name = "account_number", length = 50)
    private String accountNumber;

    @Column(name = "period")
    private String period; // Financial year or specific period

    @Column(name = "remarks", length = 500)
    private String remarks;

    @Column(name = "is_disputed")
    @Builder.Default
    private Boolean isDisputed = false;
}

