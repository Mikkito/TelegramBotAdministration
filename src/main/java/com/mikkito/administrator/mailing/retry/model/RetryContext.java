package com.mikkito.administrator.mailing.retry.model;

import java.time.OffsetDateTime;
import java.util.UUID;

import lombok.*;

import com.mikkito.administrator.mailing.delivery.enums.DeliveryStatus;
import com.mikkito.administrator.mailing.executor.sender.model.SendResult;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RetryContext {

    private UUID deliveryRecordId;
    private UUID mailingId;
    private UUID userId;
    private String channel;

    private int retryCount;
    private int maxRetries;

    private DeliveryStatus status;

    private SendResult lastResult;

    private OffsetDateTime lastAttemptAt;
}