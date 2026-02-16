package com.mikkito.administrator.mailing.executor.retry.builder;

import java.time.OffsetDateTime;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import com.mikkito.administrator.mailing.delivery.entity.DeliveryAttempt;
import com.mikkito.administrator.mailing.delivery.entity.DeliveryRecord;
import com.mikkito.administrator.mailing.executor.retry.model.RetryContext;
import com.mikkito.administrator.mailing.executor.sender.model.SendResult;

@Component
@RequiredArgsConstructor
public class RetryContextBuilderImpl implements RetryContextBuilder {

    @Override
    public RetryContext build(
            DeliveryRecord record,
            DeliveryAttempt attempt,
            SendResult result
    ) {
        return RetryContext.builder()
            .mailingId(record.getMailingId())
            .jobId(record.getJobId())
            .recordId(record.getId())
            .userId(record.getUserId())
            .channel(record.getChannel().name())

            .attemptNumber(attempt.getAttemptNumber())
            .retryCount(record.getRetryCount())
            .maxRetries(record.getMaxRetries())

            .errorType(result.getStatus().name())
            .errorMessage(result.getErrorMessage())

            .attemptAt(OffsetDateTime.now())

            .record(record)
            .attempt(attempt)
            .sendResult(result)
            .build();
    }
}