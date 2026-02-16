package com.mikkito.administrator.mailing.executor.retry.policy;

import java.time.OffsetDateTime;

import org.springframework.stereotype.Component;

import com.mikkito.administrator.mailing.delivery.entity.DeliveryRecord;
import com.mikkito.administrator.mailing.executor.retry.model.RetryDecision;
import com.mikkito.administrator.mailing.executor.retry.model.RetryPlan;
import com.mikkito.administrator.mailing.executor.sender.model.SendResult;
import com.mikkito.administrator.mailing.executor.sender.model.SendStatus;

@Component
public class RetryPolicyEngineImpl implements RetryPolicyEngine {

    private static final int BASE_DELAY_SECONDS = 30;
    private static final int MAX_DELAY_SECONDS = 3600;
    private static final double JITTER_RATIO = 0.2;

    @Override
    public RetryPlan evaluate(
            DeliveryRecord record,
            SendResult result
    ) {

        if (result.getStatus() == SendStatus.SKIPPED) {
            return RetryPlan.builder()
                .decision(RetryDecision.SKIP)
                .reason("Skipped by sender")
                .build();
        }

        if (result.getStatus() == SendStatus.SUCCESS) {
            return RetryPlan.builder()
                .decision(RetryDecision.SKIP)
                .reason("Already successful")
                .build();
        }

        if (result.getStatus() != SendStatus.RETRY) {
            return RetryPlan.builder()
                .decision(RetryDecision.DEAD)
                .reason("Non-retryable failure")
                .build();
        }

        if (record.getRetryCount() >= record.getMaxRetries()) {
            return RetryPlan.builder()
                .decision(RetryDecision.DEAD)
                .reason("Retry limit reached")
                .build();
        }

        int attempt = record.getRetryCount() + 1;

        long delay = (long) (BASE_DELAY_SECONDS * Math.pow(2, attempt - 1));

        delay = Math.min(delay, MAX_DELAY_SECONDS);

        delay = applyJitter(delay);

        return RetryPlan.builder()
            .decision(RetryDecision.RETRY)
            .nextRetryAt(OffsetDateTime.now().plusSeconds(delay))
            .reason("Retry scheduled")
            .build();
    }

    private long applyJitter(long delay) {

        double jitter = delay * JITTER_RATIO;
        double min = delay - jitter;
        double max = delay + jitter;

        return (long) (min + Math.random() * (max - min));
    }
}