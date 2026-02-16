package com.mikkito.administrator.mailing.executor.model;

import java.util.UUID;

import lombok.*;

/**
 * Normalized delivery recipient.
 *
 * Execution-layer model.
 * Not persisted.
 * Not JPA entity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecipientTarget {

    /* =========================
       Identity
       ========================= */

    /** Internal user id */
    private UUID userId;

    /* =========================
       Business
       ========================= */

    private String firstName;
    private String lastName;
    private String fullName;

    /* =========================
       Channels
       ========================= */

    /** Email address */
    private String email;

    /** Telegram chat id */
    private Long telegramId;

    /* =========================
       Routing
       ========================= */

    /** Preferred channel */
    private String preferredChannel;

}