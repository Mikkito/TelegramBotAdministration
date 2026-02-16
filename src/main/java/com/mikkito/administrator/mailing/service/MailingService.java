package com.mikkito.administrator.mailing.service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mikkito.administrator.mailing.domain.entity.Mailing;
import com.mikkito.administrator.mailing.domain.enums.MailingStatus;
import com.mikkito.administrator.mailing.domain.enums.MailingType;
import com.mikkito.administrator.mailing.repository.MailingRepository;

/**
 * Core mailing domain service.
 *
 * Acts as domain orchestrator and state-machine controller.
 *
 * Responsibilities:
 * - lifecycle management
 * - state transitions
 * - business validation
 * - invariants protection
 * - scheduling logic
 * - retry orchestration
 * - execution orchestration
 *
 * This is NOT a CRUD service.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MailingService {

    private final MailingRepository mailingRepository;

    /* ============================================================
       Creation
       ============================================================ */

    /**
     * Create new mailing draft.
     */
    @Transactional
    public Mailing createDraft(Mailing mailing) {
        mailing.setStatus(MailingStatus.DRAFT);
        mailing.setCreatedAt(OffsetDateTime.now());
        mailing.setUpdatedAt(OffsetDateTime.now());

        validateNewMailing(mailing);

        Mailing saved = mailingRepository.save(mailing);

        log.info("Mailing draft created: {}", saved.getId());
        return saved;
    }

    /* ============================================================
       Scheduling
       ============================================================ */

    /**
     * Schedule mailing for execution.
     */
    @Transactional
    public void schedule(UUID mailingId, OffsetDateTime scheduledAt) {
        Mailing mailing = get(mailingId);

        assertStatus(mailing, MailingStatus.DRAFT, MailingStatus.EDITABLE);

        mailing.setScheduledAt(scheduledAt);
        mailing.setStatus(MailingStatus.SCHEDULED);
        mailing.setUpdatedAt(OffsetDateTime.now());

        mailingRepository.save(mailing);

        log.info("Mailing scheduled: {} at {}", mailingId, scheduledAt);
    }

    /**
     * Move scheduled mailings to queue.
     */
    @Transactional
    public List<Mailing> moveReadyToQueue(OffsetDateTime now) {
        List<Mailing> ready = mailingRepository.findReadyForScheduling(
            MailingStatus.SCHEDULED,
            now
        );

        for (Mailing mailing : ready) {
            mailing.setStatus(MailingStatus.QUEUED);
            mailing.setUpdatedAt(OffsetDateTime.now());
        }

        mailingRepository.saveAll(ready);

        return ready;
    }

    /* ============================================================
       Execution lifecycle
       ============================================================ */

    /**
     * Mark mailing as executing.
     */
    @Transactional
    public void markExecuting(UUID mailingId) {
        atomicTransition(
            mailingId,
            MailingStatus.QUEUED,
            MailingStatus.EXECUTING
        );
    }

    /**
     * Mark mailing as sent.
     */
    @Transactional
    public void markSent(UUID mailingId) {
        atomicTransition(
            mailingId,
            MailingStatus.EXECUTING,
            MailingStatus.SENT
        );
    }

    /**
     * Mark mailing as failed.
     */
    @Transactional
    public void markFailed(UUID mailingId, String error) {
        Mailing mailing = get(mailingId);

        mailing.setLastError(error);
        mailing.setRetryCount(mailing.getRetryCount() + 1);
        mailing.setStatus(MailingStatus.FAILED);
        mailing.setUpdatedAt(OffsetDateTime.now());

        mailingRepository.save(mailing);

        log.error("Mailing failed: {} error={}", mailingId, error);
    }

    /**
     * Retry mailing.
     */
    @Transactional
    public void retry(UUID mailingId) {
        Mailing mailing = get(mailingId);

        if (mailing.getRetryCount() >= mailing.getMaxRetries()) {
            throw new IllegalStateException("Max retries exceeded");
        }

        mailing.setStatus(MailingStatus.RETRYING);
        mailing.setUpdatedAt(OffsetDateTime.now());

        mailingRepository.save(mailing);
    }

    /**
     * Requeue retrying mailing.
     */
    @Transactional
    public void requeue(UUID mailingId) {
        atomicTransition(
            mailingId,
            MailingStatus.RETRYING,
            MailingStatus.QUEUED
        );
    }

    /* ============================================================
       Campaigns / recurring
       ============================================================ */

    /**
     * Activate recurring campaign.
     */
    @Transactional
    public void activateCampaign(UUID mailingId) {
        Mailing mailing = get(mailingId);

        if (mailing.getType() != MailingType.RECURRING) {
            throw new IllegalStateException("Not a recurring mailing");
        }

        mailing.setStatus(MailingStatus.SCHEDULED);
        mailing.setUpdatedAt(OffsetDateTime.now());

        mailingRepository.save(mailing);
    }

    /* ============================================================
       Cancel / stop
       ============================================================ */

    /**
     * Cancel mailing.
     */
    @Transactional
    public void cancel(UUID mailingId) {
        Mailing mailing = get(mailingId);

        if (mailing.getStatus().isFinal()) {
            throw new IllegalStateException("Cannot cancel final state mailing");
        }

        mailing.setStatus(MailingStatus.CANCELLED);
        mailing.setUpdatedAt(OffsetDateTime.now());

        mailingRepository.save(mailing);
    }

    /* ============================================================
       Internal helpers
       ============================================================ */

    private Mailing get(UUID id) {
        return mailingRepository.findById(id)
            .orElseThrow(() -> new IllegalStateException("Mailing not found: " + id));
    }

    private void atomicTransition(
        UUID id,
        MailingStatus from,
        MailingStatus to
    ) {
        int updated = mailingRepository.updateStatusAtomic(id, from, to);

        if (updated == 0) {
            throw new IllegalStateException(
                "Invalid state transition " + from + " -> " + to
            );
        }

        log.info("Mailing {} transition {} -> {}", id, from, to);
    }

    private void assertStatus(Mailing mailing, MailingStatus... allowed) {
        for (MailingStatus s : allowed) {
            if (mailing.getStatus() == s) return;
        }
        throw new IllegalStateException(
            "Invalid status: " + mailing.getStatus()
        );
    }

    private void validateNewMailing(Mailing mailing) {
        if (mailing.getTitle() == null || mailing.getTitle().isBlank()) {
            throw new IllegalArgumentException("Mailing title is required");
        }
        if (mailing.getType() == null) {
            throw new IllegalArgumentException("Mailing type is required");
        }
    }
}