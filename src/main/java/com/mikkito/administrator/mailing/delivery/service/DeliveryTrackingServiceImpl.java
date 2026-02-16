package com.mikkito.administrator.mailing.delivery.service;

import java.time.OffsetDateTime;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mikkito.administrator.mailing.delivery.entity.*;
import com.mikkito.administrator.mailing.delivery.enums.*;
import com.mikkito.administrator.mailing.delivery.repository.*;
import com.mikkito.administrator.mailing.executor.delivery.model.DeliveryJob;
import com.mikkito.administrator.mailing.executor.sender.model.SendResult;
import com.mikkito.administrator.mailing.executor.sender.model.SendStatus;


// СЕРВИС НУЖНО АКТУАЛИЗИРОВАТЬ
@Service
@RequiredArgsConstructor
public class DeliveryTrackingServiceImpl implements DeliveryTrackingService {

    private final DeliveryRecordRepository recordRepository;
    private final DeliveryAttemptRepository attemptRepository;

    @Override
    @Transactional
    public DeliveryRecord initRecord(DeliveryJob job) {

        return recordRepository
            .findByMailingIdAndUserIdAndChannel(
                job.getMailingId(),
                job.getRecipient().getUserId(),
                job.getChannel()
            )
            .orElseGet(() -> {

                DeliveryRecord record = DeliveryRecord.builder()
                    .mailingId(job.getMailingId())
                    .jobId(job.getJobId())
                    .userId(job.getRecipient().getUserId())
                    .channel(job.getChannel())
                    .status(DeliveryStatus.PENDING)
                    .retryCount(0)
                    .maxRetries(job.getMaxRetries())
                    .scheduledAt(job.getScheduledAt())
                    .build();

                return recordRepository.save(record);
            });
    }

    @Override
    @Transactional
    public void markScheduled(DeliveryRecord record) {

        record.setStatus(DeliveryStatus.SCHEDULED);
        recordRepository.save(record);
    }

    @Override
    @Transactional
    public DeliveryAttempt startAttempt(DeliveryRecord record) {

        DeliveryAttempt attempt = DeliveryAttempt.builder()
            .deliveryRecord(record)
            .status(AttemptStatus.RETRY)
            .attemptNumber(record.getRetryCount() + 1)
            .startedAt(OffsetDateTime.now())
            .build();

        record.setStatus(DeliveryStatus.PROCESSING);

        recordRepository.save(record);
        return attemptRepository.save(attempt);
    }

    @Override
    @Transactional
    public void completeSuccess(
            DeliveryRecord record,
            DeliveryAttempt attempt,
            SendResult result
    ) {

        attempt.setFinishedAt(OffsetDateTime.now());
        attempt.setStatus(AttemptStatus.SUCCESS);
        attempt.setExternalMessageId(result.getExternalMessageId());

        record.setStatus(DeliveryStatus.SENT);
        record.setSentAt(OffsetDateTime.now());
        record.setExternalMessageId(result.getExternalMessageId());

        attemptRepository.save(attempt);
        recordRepository.save(record);
    }

    @Override
    @Transactional
    public void completeFailure(
            DeliveryRecord record,
            DeliveryAttempt attempt,
            SendResult result
    ) {

        attempt.setFinishedAt(OffsetDateTime.now());
        attempt.setStatus(
            result.getStatus() == SendStatus.RETRY
                ? AttemptStatus.RETRY
                : AttemptStatus.FAILED
        );
        attempt.setErrorMessage(result.getErrorMessage());
        attempt.setExternalMessageId(result.getExternalMessageId());

        record.setLastError(result.getErrorMessage());
        record.setRetryCount(record.getRetryCount() + 1);

        record.setStatus(
            result.getStatus() == SendStatus.RETRY
                ? DeliveryStatus.RETRYING
                : DeliveryStatus.FAILED
        );

        attemptRepository.save(attempt);
        recordRepository.save(record);
    }

    @Override
    @Transactional
    public void markDead(DeliveryRecord record, String reason) {

        record.setStatus(DeliveryStatus.DEAD);
        record.setLastError(reason);

        recordRepository.save(record);
    }
}