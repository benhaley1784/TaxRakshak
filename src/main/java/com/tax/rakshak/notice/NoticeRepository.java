package com.tax.rakshak.notice;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Notice entity
 */
@Repository
public interface NoticeRepository extends JpaRepository<Notice, Long> {

    Optional<Notice> findByDin(String din);

    List<Notice> findByUserId(Long userId);

    Page<Notice> findByUserId(Long userId, Pageable pageable);

    List<Notice> findByUserIdAndStatus(Long userId, Notice.NoticeStatus status);

    List<Notice> findByUserIdAndNoticeType(Long userId, NoticeType noticeType);

    @Query("SELECT n FROM Notice n WHERE n.userId = :userId AND n.dueDate <= :date AND n.status NOT IN ('SUBMITTED', 'RESOLVED', 'CLOSED')")
    List<Notice> findUpcomingDueDatesByUserId(Long userId, LocalDate date);

    @Query("SELECT n FROM Notice n WHERE n.dueDate <= :date AND n.status NOT IN ('SUBMITTED', 'RESOLVED', 'CLOSED')")
    List<Notice> findAllUpcomingDueDates(LocalDate date);

    @Query("SELECT COUNT(n) FROM Notice n WHERE n.userId = :userId AND n.status = 'PENDING_REVIEW'")
    long countPendingNoticesByUserId(Long userId);

    @Query("SELECT n FROM Notice n WHERE n.userId = :userId AND n.status IN ('PENDING_REVIEW', 'UNDER_REVIEW') ORDER BY n.dueDate ASC")
    List<Notice> findActiveNoticesByUserId(Long userId);
}

