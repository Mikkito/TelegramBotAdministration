package com.mikkito.administrator.mailing.executor.delivery.model;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import lombok.*;

import com.mikkito.administrator.mailing.domain.enums.DeliveryChannel;
import com.mikkito.administrator.mailing.executor.model.RecipientTarget;
import com.mikkito.administrator.mailing.resolver.attachment.model.ResolvedAttachment;

/**
 * Final delivery task.
 * Atomic execution unit.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryJob {

    private UUID jobId;

    private UUID mailingId;

    private DeliveryChannel channel;

    private RecipientTarget recipient;

    private DeliveryChannelPayload payload;

    private List<ResolvedAttachment> attachments;

    private OffsetDateTime scheduledAt;

    private int retryCount;
    private int maxRetries;

    private OffsetDateTime createdAt;
}