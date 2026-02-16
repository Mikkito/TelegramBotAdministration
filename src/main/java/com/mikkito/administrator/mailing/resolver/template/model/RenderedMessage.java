package com.mikkito.administrator.mailing.resolver.template.model;

import java.util.UUID;

import lombok.*;

/**
 * Rendered message payload.
 *
 * Pure execution DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RenderedMessage {

    private UUID userId;

    private String subject;

    private String textContent;

    private String htmlContent;

    private String telegramContent;
}