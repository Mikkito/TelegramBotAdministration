package com.mikkito.administrator.mailing.delivery.entity;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.*;

import com.mikkito.administrator.mailing.delivery.enums.AttemptStatus;

/**
 * Delivery attempt history.
 */
@Entity
@Table(
    name = "delivery_attempts",
    indexes = {
        @Index(name = "idx_attempt_record", columnList = "delivery_record_id"),
        @Index(name = "idx_attempt_status", columnList = "status")
    }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryAttempt {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_record_id", nullable = false)
    private DeliveryRecord deliveryRecord;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private AttemptStatus status;

    @Column(name = "error_type", length = 64)
    private String errorType;

    @Column(name = "error_message", length = 2048)
    private String errorMessage;

    @Column(name = "external_message_id", length = 512)
    private String externalMessageId;

    @Column(name = "attempt_number", nullable = false)
    private int attemptNumber;

    @Column(name = "started_at", nullable = false)
    private OffsetDateTime startedAt;

    @Column(name = "finished_at")
    private OffsetDateTime finishedAt;
}