package com.mikkito.administrator.mailing.delivery.entity;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.*;

import com.mikkito.administrator.mailing.delivery.enums.DeliveryStatus;
import com.mikkito.administrator.mailing.domain.enums.DeliveryChannel;

/**
 * Root delivery record.
 * One per (mailingId + userId + channel).
 */
@Entity
@Table(
    name = "delivery_records",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_delivery_unique",
            columnNames = {"mailing_id", "user_id", "channel"}
        )
    },
    indexes = {
        @Index(name = "idx_delivery_status", columnList = "status"),
        @Index(name = "idx_delivery_mailing", columnList = "mailing_id"),
        @Index(name = "idx_delivery_user", columnList = "user_id")
    }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryRecord {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "mailing_id", nullable = false)
    private UUID mailingId;

    @Column(name = "job_id", nullable = false)
    private UUID jobId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false, length = 32)
    private DeliveryChannel channel;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private DeliveryStatus status;

    @Column(name = "retry_count", nullable = false)
    private int retryCount;

    @Column(name = "max_retries", nullable = false)
    private int maxRetries;

    @Column(name = "last_error", length = 2048)
    private String lastError;

    @Column(name = "external_message_id", length = 512)
    private String externalMessageId;

    @Column(name = "scheduled_at")
    private OffsetDateTime scheduledAt;

    @Column(name = "sent_at")
    private OffsetDateTime sentAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        this.createdAt = OffsetDateTime.now();
        this.status = DeliveryStatus.PENDING;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = OffsetDateTime.now();
    }
}