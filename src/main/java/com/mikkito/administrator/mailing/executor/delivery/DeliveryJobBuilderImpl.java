package com.mikkito.administrator.mailing.executor.delivery;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import com.mikkito.administrator.mailing.builder.model.MessageContent;
import com.mikkito.administrator.mailing.domain.entity.Mailing;
import com.mikkito.administrator.mailing.domain.enums.DeliveryChannel;
import com.mikkito.administrator.mailing.executor.delivery.model.*;
import com.mikkito.administrator.mailing.executor.model.RecipientTarget;
import com.mikkito.administrator.mailing.resolver.attachment.model.ResolvedAttachment;

/**
 * Builds final delivery jobs for sending.
 */
@Component
@RequiredArgsConstructor
public class DeliveryJobBuilderImpl implements DeliveryJobBuilder {

    @Override
    public List<DeliveryJob> build(
            Mailing mailing,
            List<RecipientTarget> recipients,
            List<MessageContent> contents,
            List<ResolvedAttachment> attachments
    ) {

        Map<UUID, MessageContent> contentMap =
            contents.stream().collect(Collectors.toMap(
                MessageContent::getUserId,
                c -> c
            ));

        List<DeliveryJob> jobs = new ArrayList<>();

        for (RecipientTarget recipient : recipients) {

            MessageContent content = contentMap.get(recipient.getUserId());
            if (content == null) continue;

            DeliveryChannel channel = mailing.getChannel();

            DeliveryChannelPayload payload = buildPayload(channel, recipient, content);

            DeliveryJob job = DeliveryJob.builder()
                .jobId(UUID.randomUUID())
                .mailingId(mailing.getId())
                .channel(channel)
                .recipient(recipient)
                .payload(payload)
                .attachments(attachments)
                .scheduledAt(mailing.getScheduledAt())
                .retryCount(mailing.getRetryCount())
                .maxRetries(mailing.getMaxRetries())
                .createdAt(OffsetDateTime.now())
                .build();

            jobs.add(job);
        }

        return jobs;
    }

    private DeliveryChannelPayload buildPayload(
            DeliveryChannel channel,
            RecipientTarget recipient,
            MessageContent content
    ) {
        return switch (channel) {
            case EMAIL -> EmailPayload.builder()
                .to(recipient.getEmail())
                .subject(content.getSubject())
                .htmlBody(content.getHtml())
                .textBody(content.getText())
                .inlineImages(content.getImages())
                .build();

            case TELEGRAM -> TelegramPayload.builder()
                .chatId(recipient.getTelegramId())
                .text(content.getText())
                .title(content.getSubject())
                .build();
        };
    }
}