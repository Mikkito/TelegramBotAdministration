package com.mikkito.administrator.mailing.retry.dlq;

import java.time.OffsetDateTime;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.mikkito.administrator.mailing.retry.model.RetryContext;

@Service
@RequiredArgsConstructor
public class DeadLetterService {

    private final DeadLetterRepository deadLetterRepository;

    public void push(RetryContext ctx, String reason) {

        DeadLetterRecord record = DeadLetterRecord.builder()
            .deliveryRecordId(ctx.getDeliveryRecordId())
            .mailingId(ctx.getMailingId())
            .userId(ctx.getUserId())
            .channel(ctx.getChannel())
            .reason(reason)
            .lastError(
                ctx.getLastResult() != null
                    ? ctx.getLastResult().getErrorMessage()
                    : null
            )
            .createdAt(OffsetDateTime.now())
            .build();

        deadLetterRepository.save(record);
    }
}