package com.mikkito.administrator.mailing.executor;

import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mikkito.administrator.mailing.domain.entity.Mailing;
import com.mikkito.administrator.mailing.domain.enums.MailingStatus;
import com.mikkito.administrator.mailing.service.MailingService;
import com.mikkito.administrator.mailing.repository.MailingRepository;

/**
 * Mailing execution orchestrator.
 *
 * Responsibilities:
 * - fetch queued mailings
 * - atomic locking
 * - execution lifecycle
 * - orchestration pipeline
 * - fault tolerance
 * - retries
 * - fan-out execution
 *
 * Does NOT:
 * - resolve recipients logic
 * - send messages
 * - manage templates
 * - manage content
 *
 * Pure orchestration engine.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MailingExecutorService {

    private final MailingRepository mailingRepository;
    private final MailingService mailingService;

    /**
     * Main execution loop.
     *
     * Polls QUEUED mailings and executes them.
     */
    @Scheduled(fixedDelayString = "${mailing.executor.delay:10000}")
    @Transactional
    public void executeQueue() {
        List<Mailing> queue = mailingRepository.findByStatus(MailingStatus.QUEUED);

        if (queue.isEmpty()) {
            return;
        }

        for (Mailing mailing : queue) {
            try {
                processOne(mailing.getId());
            } catch (Exception e) {
                log.error("Execution error for mailing {}", mailing.getId(), e);
            }
        }
    }

    /**
     * Process single mailing execution pipeline.
     */
    @Transactional
    public void processOne(UUID mailingId) {

        // ===== Atomic lock =====
        try {
            mailingService.markExecuting(mailingId);
        } catch (Exception e) {
            // Already taken by another executor
            return;
        }

        Mailing mailing = mailingRepository.findById(mailingId)
            .orElseThrow(() -> new IllegalStateException("Mailing not found"));

        try {
            log.info("Executing mailing {}", mailingId);

            // ===== Execution pipeline =====

            /*
             * 1. Resolve recipients
             * 2. Resolve template
             * 3. Resolve content
             * 4. Resolve attachments
             * 5. Build delivery jobs
             * 6. Dispatch to senders
             */

            // Пока pipeline не реализован — заглушка:
            simulateExecution(mailing);

            // ===== Success =====
            mailingService.markSent(mailingId);

            log.info("Mailing {} sent successfully", mailingId);

        } catch (Exception ex) {

            log.error("Mailing {} failed", mailingId, ex);

            mailingService.markFailed(
                mailingId,
                ex.getMessage()
            );
        }
    }

    /**
     * Retry processor.
     */
    @Scheduled(fixedDelayString = "${mailing.executor.retry.delay:60000}")
    @Transactional
    public void processRetries() {
        List<Mailing> failed = mailingRepository.findByStatus(MailingStatus.FAILED);

        for (Mailing mailing : failed) {
            try {
                mailingService.retry(mailing.getId());
                mailingService.requeue(mailing.getId());
            } catch (Exception e) {
                log.error("Retry failed for mailing {}", mailing.getId(), e);
            }
        }
    }

    /* ============================================================
       Internal pipeline stub
       ============================================================ */

    private void simulateExecution(Mailing mailing) {
        // Это временно, будет заменено реальным pipeline:
        // Resolver → Builder → Dispatcher → Sender
        try {
            Thread.sleep(50); // имитация работы
        } catch (InterruptedException ignored) {}
    }
}