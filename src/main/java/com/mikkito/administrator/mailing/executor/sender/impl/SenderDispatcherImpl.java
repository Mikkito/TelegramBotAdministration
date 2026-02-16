package com.mikkito.administrator.mailing.executor.sender.impl;

import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

import com.mikkito.administrator.mailing.delivery.entity.DeliveryAttempt;
import com.mikkito.administrator.mailing.delivery.entity.DeliveryRecord;
import com.mikkito.administrator.mailing.delivery.enums.DeliveryStatus;
import com.mikkito.administrator.mailing.delivery.service.DeliveryTrackingService;
import com.mikkito.administrator.mailing.executor.delivery.model.DeliveryJob;
import com.mikkito.administrator.mailing.executor.retry.builder.RetryContextBuilder;
import com.mikkito.administrator.mailing.executor.sender.Sender;
import com.mikkito.administrator.mailing.executor.sender.SenderDispatcher;
import com.mikkito.administrator.mailing.executor.sender.SenderRegistry;
import com.mikkito.administrator.mailing.executor.sender.model.SendResult;
import com.mikkito.administrator.mailing.executor.sender.model.SendStatus;
import com.mikkito.administrator.mailing.retry.orchestrator.RetryOrchestrator;

/**
 * Core dispatch engine.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SenderDispatcherImpl implements SenderDispatcher {

    private final SenderRegistry senderRegistry;
    private final DeliveryTrackingService trackingService;
    private final RetryContextBuilder retryContextBuilder;
    private final RetryOrchestrator retryOrchestrator;

    @Override
    public void dispatch(List<DeliveryJob> jobs) {

        for (DeliveryJob job : jobs) {
            processSingle(job);
        }
    }

    private void processSingle(DeliveryJob job) {

        var record = trackingService.getOrCreateRecord(job);

        if (record.getStatus() == DeliveryStatus.SENT) {
            log.debug("Skip already delivered jobId={}", job.getJobId());
            return;
        }

        var attempt = trackingService.startAttempt(record);

        SendResult result;

        try {
            Sender sender = senderRegistry.getSender(job.getChannel());
            result = sender.send(job);

        } catch (Exception ex) {

            log.error("Unexpected send failure jobId={}", job.getJobId(), ex);

            result = SendResult.builder()
                    .status(SendStatus.FAILED)
                    .errorMessage(ex.getMessage())
                    .build();
        }

        handleResult(record, attempt, result);
    }

    private void handleResult(
            DeliveryRecord record,
            DeliveryAttempt attempt,
            SendResult result) {

        switch (result.getStatus()) {

            case SUCCESS -> {
                trackingService.completeSuccess(record, attempt, result);
            }

            case RETRY -> {
                trackingService.completeRetry(record, attempt, result);

                var retryContext =
                        retryContextBuilder.build(record, attempt, result);

                retryOrchestrator.handle(retryContext);
            }

            case FAILED -> {
                trackingService.completeFailure(record, attempt, result);

                var retryContext =
                        retryContextBuilder.build(record, attempt, result);

                retryOrchestrator.handle(retryContext);
            }

            case SKIPPED -> {
                trackingService.completeSkipped(record, attempt, result);
            }
        }
    }
}