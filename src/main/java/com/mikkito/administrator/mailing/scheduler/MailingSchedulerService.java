package com.mikkito.administrator.mailing.scheduler;

import java.time.OffsetDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mikkito.administrator.mailing.domain.entity.Mailing;
import com.mikkito.administrator.mailing.service.MailingService;

/**
 * Mailing scheduling orchestrator.
 *
 * Responsibilities:
 * - time-based polling
 * - cron execution
 * - scheduled batch processing
 * - moving scheduled mailings into execution queue
 *
 * This service does NOT execute mailings.
 * It only moves them to QUEUED state.
 *
 * Production responsibilities:
 * - idempotency
 * - batching
 * - atomic transitions
 * - cluster-safe execution
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MailingSchedulerService {

    private final MailingService mailingService;

    /**
     * Poll scheduled mailings and move ready ones to queue.
     *
     * Runs every 30 seconds.
     */
    @Scheduled(fixedDelayString = "${mailing.scheduler.delay:30000}")
    @Transactional
    public void scheduleDueMailings() {
        OffsetDateTime now = OffsetDateTime.now();

        List<Mailing> ready = mailingService.moveReadyToQueue(now);

        if (!ready.isEmpty()) {
            log.info("Scheduler queued {} mailings", ready.size());
        }
    }

    /**
     * Cron campaigns processor.
     *
     * Runs every minute.
     */
    @Scheduled(cron = "${mailing.scheduler.campaign.cron:0 * * * * *}")
    @Transactional
    public void processCampaigns() {
        // TODO:
        // 1. fetch recurring mailings
        // 2. calculate next execution time
        // 3. generate execution instances
        // 4. queue them
        //
        // Реализация будет после Executor слоя
    }
}