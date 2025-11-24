package com.tax.rakshak.ais;

import com.tax.rakshak.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for AisData entity
 */
@Repository
public interface AisDataRepository extends JpaRepository<AisData, Long> {

    /**
     * Find AIS data by user
     */
    List<AisData> findByUserOrderByFinancialYearDesc(User user);

    /**
     * Find AIS data by user and financial year
     */
    Optional<AisData> findByUserAndFinancialYear(User user, String financialYear);

    /**
     * Find AIS data by user and assessment year
     */
    Optional<AisData> findByUserAndAssessmentYear(User user, String assessmentYear);

    /**
     * Find AIS data by user and parsing status
     */
    List<AisData> findByUserAndParsingStatus(User user, String parsingStatus);

    /**
     * Get total TDS for user in financial year
     */
    @Query("SELECT SUM(a.totalTds) FROM AisData a WHERE a.user = :user AND a.financialYear = :financialYear AND a.parsingStatus = 'SUCCESS'")
    Double getTotalTdsForYear(@Param("user") User user, @Param("financialYear") String financialYear);

    /**
     * Get total TCS for user in financial year
     */
    @Query("SELECT SUM(a.totalTcs) FROM AisData a WHERE a.user = :user AND a.financialYear = :financialYear AND a.parsingStatus = 'SUCCESS'")
    Double getTotalTcsForYear(@Param("user") User user, @Param("financialYear") String financialYear);

    /**
     * Count AIS data by parsing status
     */
    long countByParsingStatus(String parsingStatus);

    /**
     * Check if AIS exists for user and financial year
     */
    boolean existsByUserAndFinancialYear(User user, String financialYear);

    /**
     * Get financial years with AIS data for user
     */
    @Query("SELECT DISTINCT a.financialYear FROM AisData a WHERE a.user = :user ORDER BY a.financialYear DESC")
    List<String> getFinancialYearsWithAis(@Param("user") User user);
}

