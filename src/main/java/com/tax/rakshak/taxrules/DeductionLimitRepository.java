package com.tax.rakshak.taxrules;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for DeductionLimit entity
 */
@Repository
public interface DeductionLimitRepository extends JpaRepository<DeductionLimit, Long> {

    /**
     * Find deduction limit by section code and financial year
     */
    @Query("SELECT d FROM DeductionLimit d WHERE d.sectionCode = :sectionCode AND d.financialYear = :financialYear AND d.active = true")
    List<DeductionLimit> findBySectionCodeAndFinancialYearAndActiveTrue(
            @Param("sectionCode") String sectionCode,
            @Param("financialYear") String financialYear
    );

    /**
     * Find deduction limit by section code, sub-category, and financial year
     */
    @Query("SELECT d FROM DeductionLimit d WHERE d.sectionCode = :sectionCode AND d.subCategory = :subCategory AND d.financialYear = :financialYear AND d.active = true")
    Optional<DeductionLimit> findBySectionCodeAndSubCategoryAndFinancialYearAndActiveTrue(
            @Param("sectionCode") String sectionCode,
            @Param("subCategory") String subCategory,
            @Param("financialYear") String financialYear
    );

    /**
     * Find all deduction limits for a financial year
     */
    @Query("SELECT d FROM DeductionLimit d WHERE d.financialYear = :financialYear AND d.active = true ORDER BY d.sectionCode")
    List<DeductionLimit> findByFinancialYearAndActiveTrue(@Param("financialYear") String financialYear);

    /**
     * Find deduction limits by section code, financial year, and age range
     */
    @Query("SELECT d FROM DeductionLimit d WHERE d.sectionCode = :sectionCode AND d.financialYear = :financialYear AND d.active = true AND (:age BETWEEN d.ageFrom AND d.ageTo OR (d.ageFrom IS NULL AND d.ageTo IS NULL))")
    List<DeductionLimit> findBySectionCodeAndFinancialYearAndAge(
            @Param("sectionCode") String sectionCode,
            @Param("financialYear") String financialYear,
            @Param("age") Integer age
    );
}

