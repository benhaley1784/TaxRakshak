package com.tax.rakshak.taxrules;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Deduction Limit entity for Chapter VI-A deductions
 * Stores limits for 80C, 80D, 80CCD(1B), etc.
 */
@Entity
@Table(name = "deduction_limits", indexes = {
    @Index(name = "idx_deduction_section_fy", columnList = "section_code, financial_year"),
    @Index(name = "idx_deduction_active", columnList = "active")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeductionLimit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "section_code", nullable = false, length = 20)
    private String sectionCode;  // e.g., "80C", "80D", "80CCD1B"

    @Column(name = "section_name", nullable = false, length = 100)
    private String sectionName;  // e.g., "Life Insurance, PPF, ELSS"

    @Column(name = "financial_year", nullable = false, length = 10)
    private String financialYear;  // e.g., "2024-25"

    @Column(name = "max_limit", nullable = false, precision = 15, scale = 2)
    private BigDecimal maxLimit;

    @Column(name = "sub_category", length = 50)
    private String subCategory;  // e.g., "SELF", "SENIOR_CITIZEN", "SUPER_SENIOR"

    @Column(name = "age_from")
    private Integer ageFrom;

    @Column(name = "age_to")
    private Integer ageTo;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "conditions", length = 2000)
    private String conditions;
}

