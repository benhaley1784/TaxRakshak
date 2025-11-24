package com.tax.rakshak.document;

import com.tax.rakshak.user.User;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Document entity
 */
@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {


    @Query("SELECT d FROM Document d WHERE d.status = :status AND d.lastModifiedDate < :thresholdTime")
    List<Document> findPendingDocumentsOlderThan(DocumentStatus status, LocalDateTime thresholdTime);

    List<Document> findByUserAndStatus(User user, DocumentStatus status);

    // Admin dashboard queries

    long countByStatus(DocumentStatus status);

    long countByUser(User user);

    long countByUserAndStatus(User user, DocumentStatus status);

    Page<Document> findByStatus(DocumentStatus status, Pageable pageable);

    Page<Document> findByUser(User user, Pageable pageable);

    List<Document> findByStatus(DocumentStatus status);
    List<Document> findByStatusAndProcessedAtBefore(DocumentStatus status,LocalDateTime thresholdTime);

    Optional<Document> findByIdAndUser(Long id, User user);

  /**
   * Get total storage used by user (sum of all file sizes)
   * Excludes deleted documents
   */
  @Query("SELECT COALESCE(SUM(d.fileSize), 0) FROM Document d WHERE d.user = :user AND d.status != com.tax.rakshak.document.DocumentStatus.DELETED")
  Long getTotalStorageUsedByUser(@Param("user") User user);
}