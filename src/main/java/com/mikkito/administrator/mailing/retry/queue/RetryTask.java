package com.mikkito.administrator.mailing.retry.queue;

import java.time.OffsetDateTime;
import java.util.UUID;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RetryTask {

    private UUID deliveryRecordId;
    private UUID mailingId;
    private UUID userId;
    private String channel;

    private int retryCount;
    private int maxRetries;

    private OffsetDateTime scheduledAt;

    private String reason;
}