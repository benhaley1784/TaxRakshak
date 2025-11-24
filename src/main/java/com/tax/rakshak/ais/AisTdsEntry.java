package com.tax.rakshak.ais;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entity for TDS (Tax Deducted at Source) entries in AIS
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ais_tds_entries")
@ToString(exclude = "aisData")
@EqualsAndHashCode(exclude = "aisData")
public class AisTdsEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ais_data_id", nullable = false)
    private AisData aisData;

    @Column(name = "deductor_name", length = 255)
    private String deductorName;

    @Column(name = "deductor_tan", length = 20)
    private String deductorTan;

    @Column(name = "deductor_pan", length = 20)
    private String deductorPan;

    @Column(name = "section_code", length = 20)
    @Enumerated(EnumType.STRING)
    private TdsSection sectionCode; // 192, 194J, etc.

    @Column(name = "transaction_date")
    private String transactionDate;

    @Column(name = "gross_amount", precision = 15, scale = 2)
    private BigDecimal grossAmount;

    @Column(name = "tds_amount", precision = 15, scale = 2)
    private BigDecimal tdsAmount;

    @Column(name = "challan_number", length = 50)
    private String challanNumber;

    @Column(name = "acknowledgment_number", length = 50)
    private String acknowledgmentNumber;

    @Column(name = "remarks", length = 500)
    private String remarks;

    @Column(name = "is_disputed")
    @Builder.Default
    private Boolean isDisputed = false;
}

