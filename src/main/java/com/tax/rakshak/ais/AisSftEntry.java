package com.tax.rakshak.ais;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entity for SFT (Statement of Financial Transactions) entries in AIS
 * High-value transactions reported by banks, mutual funds, etc.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ais_sft_entries")
@ToString(exclude = "aisData")
@EqualsAndHashCode(exclude = "aisData")
public class AisSftEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ais_data_id", nullable = false)
    private AisData aisData;

    @Column(name = "reporter_name", length = 255)
    private String reporterName;

    @Column(name = "reporter_type", length = 50)
    @Enumerated(EnumType.STRING)
    private SftReporterType reporterType;

    @Column(name = "transaction_type", length = 50)
    @Enumerated(EnumType.STRING)
    private SftTransactionType transactionType;

    @Column(name = "transaction_date")
    private String transactionDate;

    @Column(name = "transaction_amount", precision = 15, scale = 2)
    private BigDecimal transactionAmount;

    @Column(name = "account_number", length = 50)
    private String accountNumber;

    @Column(name = "remarks", length = 500)
    private String remarks;

    @Column(name = "is_disputed")
    @Builder.Default
    private Boolean isDisputed = false;
}

