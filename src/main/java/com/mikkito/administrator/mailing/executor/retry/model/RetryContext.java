package com.mikkito.administrator.mailing.executor.retry.model;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.mikkito.administrator.mailing.delivery.entity.DeliveryAttempt;
import com.mikkito.administrator.mailing.delivery.entity.DeliveryRecord;
import com.mikkito.administrator.mailing.executor.sender.model.SendResult;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RetryContext {

    private UUID mailingId;
    private UUID jobId;
    private UUID recordId;
    private UUID userId;

    private String channel;

    private int attemptNumber;
    private int retryCount;
    private int maxRetries;

    private String errorType;
    private String errorMessage;

    private OffsetDateTime attemptAt;

    private DeliveryRecord record;
    private DeliveryAttempt attempt;
    private SendResult sendResult;
}