package com.mikkito.administrator.mailing.repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mikkito.administrator.mailing.domain.entity.Mailing;
import com.mikkito.administrator.mailing.domain.enums.MailingStatus;
import com.mikkito.administrator.mailing.domain.enums.MailingType;

import jakarta.persistence.LockModeType;

/**
 * Mailing repository.
 *
 * Core persistence interface for mailing lifecycle.
 *
 * Supports:
 * - scheduling
 * - execution queue
 * - retry logic
 * - locking
 * - batching
 * - status transitions
 * - scheduler polling
 * - executor polling
 *
 * Production-ready repository.
 */
@Repository
public interface MailingRepository extends JpaRepository<Mailing, UUID> {

    /* ============================================================
       Basic queries
       ============================================================ */

    Optional<Mailing> findById(UUID id);

    List<Mailing> findByStatus(MailingStatus status);

    Page<Mailing> findByStatus(MailingStatus status, Pageable pageable);

    List<Mailing> findByType(MailingType type);

    /* ============================================================
       Scheduler queries
       ============================================================ */

    /**
     * Find mailings scheduled for execution.
     */
    @Query("""
        SELECT m FROM Mailing m
        WHERE m.status = :status
          AND m.scheduledAt IS NOT NULL
          AND m.scheduledAt <= :now
        ORDER BY m.scheduledAt ASC
    """)
    List<Mailing> findReadyForScheduling(
        @Param("status") MailingStatus status,
        @Param("now") OffsetDateTime now
    );

    /**
     * Batch scheduler polling.
     */
    @Query("""
        SELECT m FROM Mailing m
        WHERE m.status = :status
          AND m.scheduledAt IS NOT NULL
          AND m.scheduledAt <= :now
        ORDER BY m.scheduledAt ASC
    """)
    Page<Mailing> findReadyForScheduling(
        @Param("status") MailingStatus status,
        @Param("now") OffsetDateTime now,
        Pageable pageable
    );

    /* ============================================================
       Execution queue
       ============================================================ */

    /**
     * Find mailings ready for execution.
     */
    List<Mailing> findByStatusOrderByCreatedAtAsc(MailingStatus status);

    /**
     * Batch executor polling.
     */
    Page<Mailing> findByStatusOrderByCreatedAtAsc(
        MailingStatus status,
        Pageable pageable
    );

    /* ============================================================
       Locking for concurrent workers
       ============================================================ */

    /**
     * Lock mailing for execution.
     * Prevents double processing in multi-worker environment.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM Mailing m WHERE m.id = :id")
    Optional<Mailing> lockById(@Param("id") UUID id);

    /* ============================================================
       Status transitions
       ============================================================ */

    /**
     * Atomic status update.
     */
    @Modifying
    @Query("""
        UPDATE Mailing m
        SET m.status = :newStatus
        WHERE m.id = :id
          AND m.status = :currentStatus
    """)
    int updateStatusAtomic(
        @Param("id") UUID id,
        @Param("currentStatus") MailingStatus currentStatus,
        @Param("newStatus") MailingStatus newStatus
    );

    /**
     * Force status update.
     */
    @Modifying
    @Query("""
        UPDATE Mailing m
        SET m.status = :newStatus
        WHERE m.id = :id
    """)
    int forceUpdateStatus(
        @Param("id") UUID id,
        @Param("newStatus") MailingStatus newStatus
    );

    /* ============================================================
       Retry logic
       ============================================================ */

    /**
     * Find failed mailings eligible for retry.
     */
    @Query("""
        SELECT m FROM Mailing m
        WHERE m.status IN (:statuses)
          AND m.retryCount < m.maxRetries
    """)
    List<Mailing> findRetryable(
        @Param("statuses") List<MailingStatus> statuses
    );

    /* ============================================================
       Campaign / recurring
       ============================================================ */

    /**
     * Find recurring campaigns.
     */
    List<Mailing> findByTypeAndStatus(
        MailingType type,
        MailingStatus status
    );

    /* ============================================================
       Admin queries
       ============================================================ */

    /**
     * Search mailings by title.
     */
    Page<Mailing> findByTitleContainingIgnoreCase(
        String title,
        Pageable pageable
    );

}