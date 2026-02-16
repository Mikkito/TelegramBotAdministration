package com.mikkito.administrator.mailing.retry.orchestrator;

import java.time.OffsetDateTime;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import com.mikkito.administrator.mailing.retry.enums.RetryDecision;
import com.mikkito.administrator.mailing.retry.model.RetryContext;
import com.mikkito.administrator.mailing.retry.queue.RetryQueue;
import com.mikkito.administrator.mailing.retry.queue.RetryTask;
import com.mikkito.administrator.mailing.retry.dlq.DeadLetterService;
import com.mikkito.administrator.mailing.retry.engine.RetryEngine;
import com.mikkito.administrator.mailing.retry.engine.RetryScheduler;

@Service
@RequiredArgsConstructor
public class RetryOrchestrator {

    private final RetryEngine retryEngine;
    private final RetryScheduler retryScheduler;
    private final RetryQueue retryQueue;
    private final DeadLetterService deadLetterService;

    public void handle(RetryContext ctx) {

        RetryDecision decision = retryEngine.decide(ctx);

        switch (decision) {

            case RETRY -> {
                OffsetDateTime nextTime =
                        retryScheduler.scheduleNext(ctx.getRetryCount());

                RetryTask task = RetryTask.builder()
                    .deliveryRecordId(ctx.getDeliveryRecordId())
                    .mailingId(ctx.getMailingId())
                    .userId(ctx.getUserId())
                    .channel(ctx.getChannel())
                    .retryCount(ctx.getRetryCount() + 1)
                    .maxRetries(ctx.getMaxRetries())
                    .scheduledAt(nextTime)
                    .reason(
                        ctx.getLastResult() != null
                            ? ctx.getLastResult().getErrorMessage()
                            : "unknown"
                    )
                    .build();

                retryQueue.enqueue(task);
            }

            case DEAD -> {
                deadLetterService.push(
                    ctx,
                    "Max retries exceeded or fatal error"
                );
            }

            case FAIL -> {
                // nothing to do — delivery successful or terminal fail
            }
        }
    }
}