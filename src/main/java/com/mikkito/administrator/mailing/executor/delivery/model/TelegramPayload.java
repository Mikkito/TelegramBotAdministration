package com.mikkito.administrator.mailing.executor.delivery.model;

import lombok.*;

/**
 * Telegram delivery payload.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TelegramPayload implements DeliveryChannelPayload {

    private Long chatId;

    private String text;

    private String title;
}
