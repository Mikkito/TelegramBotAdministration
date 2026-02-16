package com.mikkito.administrator.mailing.domain.entity;

import com.mikkito.administrator.mailing.domain.enums.DeliveryChannel;
import com.mikkito.administrator.mailing.domain.enums.MailingStatus;
import com.mikkito.administrator.mailing.domain.enums.MailingType;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Core mailing entity.
 * <p>
 * Represents a mailing campaign, scheduled message or instant delivery action.
 * Central aggregate root for mailing subsystem.
 *
 * Supports:
 * - scheduled sending
 * - recurring campaigns
 * - multi-channel delivery (Telegram, Email)
 * - attachments
 * - inline images
 * - recipient rules
 * - template binding
 *
 * Lifecycle controlled by {@link MailingStatus}.
 */
@Entity
@Table(
        name = "mailings",
        indexes = {
                @Index(name = "idx_mailing_status", columnList = "status"),
                @Index(name = "idx_mailing_send_at", columnList = "send_at"),
                @Index(name = "idx_mailing_type", columnList = "type"),
                @Index(name = "idx_mailing_channel", columnList = "channel")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Mailing {

    /* ============================================================
       Identity
       ============================================================ */

    /**
     * Unique identifier of mailing.
     */
    @Id
    @GeneratedValue
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    /* =========================
    Business identity
    ========================= */

    /**
  	* Human-readable title for admin UI and logs.
  	*/
    @Column(nullable = false)
    private String title;
    
    /* ============================================================
       Classification
       ============================================================ */

    /**
     * Mailing type:
     * INSTANT   - immediate send
     * SCHEDULED - delayed send
     * CAMPAIGN  - recurring send (cron-based)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 32)
    private MailingType type;

    /**
     * Delivery channel.
     * EMAIL / TELEGRAM
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false, length = 32)
    private DeliveryChannel channel;

    /* ============================================================
       Template
       ============================================================ */

    /**
     * Mailing template.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "template_id", nullable = false)
    private MailingTemplate template;

    /* ============================================================
       Recipients
       ============================================================ */

    /**
     * Rule-based recipient selection.
     */
    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "recipient_rule_id", nullable = false)
    private RecipientRule recipientRule;

    /* ============================================================
       Scheduling
       ============================================================ */

    /**
     * Planned send time (for SCHEDULED).
     */
    @Column(name = "scheduled_at")
    private OffsetDateTime scheduledAt;

    /**
     * Cron expression (for CAMPAIGN).
     */
    @Column(name = "cron_expression", length = 255)
    private String cronExpression;

    /* ============================================================
       Resources
       ============================================================ */

    /**
     * Attached files.
     */
    @OneToMany(
            mappedBy = "mailing",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<MailingAttachment> attachments = new ArrayList<>();

    /**
     * Inline images.
     */
    @OneToMany(
            mappedBy = "mailing",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<MailingImage> images = new ArrayList<>();

    /* =========================
    Execution control
    ========================= */

	 /**
	  * Current retry count.
	  */
	 @Column(nullable = false)
	 private int retryCount = 0;
	
	 /**
	  * Max retry attempts.
	  */
	 @Column(nullable = false)
	 private int maxRetries = 3;
	
	 /**
	  * Last execution error.
	  */
	 @Column(length = 2000)
	 private String lastError;

    
    /* ============================================================
       State
       ============================================================ */

    /**
     * Current mailing lifecycle status.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private MailingStatus status;

    /* ============================================================
       Audit
       ============================================================ */

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @Column(name = "executed_at")
    private OffsetDateTime executedAt;

    /* ============================================================
       Lifecycle hooks
       ============================================================ */

    @PrePersist
    protected void onCreate() {
        this.createdAt = OffsetDateTime.now();
        if (this.status == null) {
            this.status = MailingStatus.DRAFT;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = OffsetDateTime.now();
    }

    /* ============================================================
       Helper methods
       ============================================================ */

    public void markScheduled() {
        this.status = MailingStatus.SCHEDULED;
    }

    public void markQueued() {
        this.status = MailingStatus.QUEUED;
    }

    public void markExecuting() {
        this.status = MailingStatus.EXECUTING;
    }

    public void markSent() {
        this.status = MailingStatus.SENT;
        this.executedAt = OffsetDateTime.now();
    }

    public void markFailed() {
        this.status = MailingStatus.FAILED;
    }
}