package com.mikkito.administrator.mailing.executor.delivery.model;

import lombok.*;

import java.util.List;

import com.mikkito.administrator.mailing.domain.entity.MailingImage;

/**
 * Email delivery payload.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailPayload implements DeliveryChannelPayload {

    private String to;

    private String subject;

    private String htmlBody;

    private String textBody;

    private List<MailingImage> inlineImages;
}