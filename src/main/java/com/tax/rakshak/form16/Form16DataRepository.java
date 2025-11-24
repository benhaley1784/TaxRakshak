package com.tax.rakshak.form16;

import com.tax.rakshak.document.Document;
import com.tax.rakshak.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Form16Data entity
 */
@Repository
public interface Form16DataRepository extends JpaRepository<Form16Data, Long> {

    /**
     * Find Form16 data by document
     */
    Optional<Form16Data> findByDocument(Document document);

    /**
     * Find Form16 data by document ID
     */
    Optional<Form16Data> findByDocumentId(Long documentId);

    /**
     * Find all Form16 data for a user
     */
    List<Form16Data> findByUser(User user);

    /**
     * Find Form16 data by user and assessment year
     */
    Optional<Form16Data> findByUserAndAssessmentYear(User user, String assessmentYear);

    /**
     * Find Form16 data by user and parsing status
     */
    List<Form16Data> findByUserAndParsingStatus(User user, String parsingStatus);

    /**
     * Get total TDS deducted for user
     */
    @Query("SELECT SUM(f.tdsDeductedYearly) FROM Form16Data f WHERE f.user = :user AND f.parsingStatus = 'SUCCESS'")
    Double getTotalTdsDeductedForUser(@Param("user") User user);

    /**
     * Count Form16 data by parsing status
     */
    long countByParsingStatus(String parsingStatus);

    /**
     * Check if Form16 exists for document
     */
    boolean existsByDocument(Document document);
}

