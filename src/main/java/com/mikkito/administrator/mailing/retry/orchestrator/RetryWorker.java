package com.mikkito.administrator.mailing.retry.orchestrator;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.mikkito.administrator.mailing.retry.queue.*;
import com.mikkito.administrator.mailing.delivery.pipeline.DeliveryPipeline;

@Component
@RequiredArgsConstructor
public class RetryWorker {

    private final RetryQueue retryQueue;
    private final DeliveryPipeline deliveryPipeline;

    /**
     * Poll retry queue and re-execute deliveries.
     */
    @Scheduled(fixedDelay = 2000)
    public void processRetries() {

        List<RetryTask> tasks = retryQueue.pollReady();

        for (RetryTask task : tasks) {
            deliveryPipeline.reExecute(
                task.getDeliveryRecordId(),
                task.getMailingId(),
                task.getUserId(),
                task.getChannel(),
                task.getRetryCount()
            );
        }
    }
}