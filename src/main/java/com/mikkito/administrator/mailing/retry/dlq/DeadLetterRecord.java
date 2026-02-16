package com.mikkito.administrator.mailing.retry.dlq;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "dead_letters")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeadLetterRecord {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "delivery_record_id", nullable = false)
    private UUID deliveryRecordId;

    @Column(name = "mailing_id", nullable = false)
    private UUID mailingId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "channel", nullable = false, length = 32)
    private String channel;

    @Column(name = "reason", length = 2048)
    private String reason;

    @Column(name = "last_error", length = 2048)
    private String lastError;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;
}
