package com.mikkito.administrator.mailing.domain.entity;

import com.mikkito.administrator.mailing.domain.enums.DeliveryChannel;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Mailing template entity.
 *
 * Represents reusable message template for mailing system.
 *
 * Supports:
 * - multi-channel content (Email, Telegram)
 * - HTML and TEXT formats
 * - dynamic placeholders
 * - inline images
 * - file attachments
 * - versioning
 * - preview rendering
 * - template reuse
 *
 * Used by {@link Mailing} as content source.
 */
@Entity
@Table(
        name = "mailing_templates",
        indexes = {
                @Index(name = "idx_template_channel", columnList = "channel"),
                @Index(name = "idx_template_active", columnList = "active"),
                @Index(name = "idx_template_name", columnList = "name")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MailingTemplate {

    /* ============================================================
       Identity
       ============================================================ */

    /**
     * Unique template identifier.
     */
    @Id
    @GeneratedValue
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    /* ============================================================
       Classification
       ============================================================ */

    /**
     * Template name (business identifier).
     */
    @Column(name = "name", nullable = false, length = 255)
    private String name;

    /**
     * Delivery channel this template is designed for.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false, length = 32)
    private DeliveryChannel channel;

    /**
     * Is template active.
     */
    @Column(name = "active", nullable = false)
    private boolean active;

    /* ============================================================
       Content
       ============================================================ */

    /**
     * Email subject or Telegram title.
     */
    @Column(name = "subject", length = 512)
    private String subject;

    /**
     * HTML body (for Email).
     */
    @Lob
    @Column(name = "html_body")
    private String htmlBody;

    /**
     * Plain text body (for Email / Telegram fallback).
     */
    @Lob
    @Column(name = "text_body")
    private String textBody;

    /**
     * Telegram message body.
     */
    @Lob
    @Column(name = "telegram_body")
    private String telegramBody;

    /* ============================================================
       Resources
       ============================================================ */

    /**
     * Default attachments for template.
     */
    @OneToMany(
            mappedBy = "template",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<MailingAttachment> attachments = new ArrayList<>();

    /**
     * Default inline images for template.
     */
    @OneToMany(
            mappedBy = "template",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    @Builder.Default
    private List<MailingImage> images = new ArrayList<>();

    /* ============================================================
       Versioning
       ============================================================ */

    /**
     * Template version.
     */
    @Column(name = "version", nullable = false)
    private Integer version;

    /**
     * Parent template (for version history).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_template_id")
    private MailingTemplate parentTemplate;

    /* ============================================================
       Audit
       ============================================================ */

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "updated_by")
    private UUID updatedBy;

    /* ============================================================
       Lifecycle hooks
       ============================================================ */

    @PrePersist
    protected void onCreate() {
        this.createdAt = OffsetDateTime.now();
        if (this.version == null) {
            this.version = 1;
        }
        if (!this.active) {
            this.active = true;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = OffsetDateTime.now();
    }

    /* ============================================================
       Business helpers
       ============================================================ */

    /**
     * Deactivate template.
     */
    public void deactivate() {
        this.active = false;
    }

    /**
     * Activate template.
     */
    public void activate() {
        this.active = true;
    }

    /**
     * Create new version of template.
     */
    public MailingTemplate newVersion() {
        return MailingTemplate.builder()
                .name(this.name)
                .channel(this.channel)
                .subject(this.subject)
                .htmlBody(this.htmlBody)
                .textBody(this.textBody)
                .telegramBody(this.telegramBody)
                .version(this.version + 1)
                .parentTemplate(this)
                .active(true)
                .build();
    }
}
