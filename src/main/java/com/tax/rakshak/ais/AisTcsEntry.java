package com.tax.rakshak.ais;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entity for TCS (Tax Collected at Source) entries in AIS
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ais_tcs_entries")
@ToString(exclude = "aisData")
@EqualsAndHashCode(exclude = "aisData")
public class AisTcsEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ais_data_id", nullable = false)
    private AisData aisData;

    @Column(name = "collector_name", length = 255)
    private String collectorName;

    @Column(name = "collector_tan", length = 20)
    private String collectorTan;

    @Column(name = "section_code", length = 20)
    @Enumerated(EnumType.STRING)
    private TcsSection sectionCode;

    @Column(name = "transaction_date")
    private String transactionDate;

    @Column(name = "gross_amount", precision = 15, scale = 2)
    private BigDecimal grossAmount;

    @Column(name = "tcs_amount", precision = 15, scale = 2)
    private BigDecimal tcsAmount;

    @Column(name = "challan_number", length = 50)
    private String challanNumber;

    @Column(name = "remarks", length = 500)
    private String remarks;

    @Column(name = "is_disputed")
    @Builder.Default
    private Boolean isDisputed = false;
}

