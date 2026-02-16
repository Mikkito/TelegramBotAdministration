package com.mikkito.administrator.mailing.domain.entity;


import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

/**
 * Mailing inline image entity.
 *
 * Represents inline content image used inside messages.
 *
 * Supported rendering:
 * - Email: cid embedding
 * - HTML: <img src="cid:...">
 * - Telegram: direct URL
 * - Preview rendering
 *
 * Storage-agnostic design:
 * - S3 / MinIO / FS / DB
 *
 * Can be attached to:
 * - Mailing
 * - MailingTemplate
 */
@Entity
@Table(
        name = "mailing_images",
        indexes = {
                @Index(name = "idx_image_mailing", columnList = "mailing_id"),
                @Index(name = "idx_image_template", columnList = "template_id"),
                @Index(name = "idx_image_storage_key", columnList = "storage_key"),
                @Index(name = "idx_image_checksum", columnList = "checksum"),
                @Index(name = "idx_image_cid", columnList = "content_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MailingImage {

    /* ============================================================
       Identity
       ============================================================ */

    /**
     * Unique image identifier.
     */
    @Id
    @GeneratedValue
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    /* ============================================================
       Relations
       ============================================================ */

    /**
     * Mailing reference.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mailing_id")
    private Mailing mailing;

    /**
     * Template reference.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id")
    private MailingTemplate template;

    /* ============================================================
       Image metadata
       ============================================================ */

    /**
     * Original file name.
     */
    @Column(name = "file_name", nullable = false, length = 512)
    private String fileName;

    /**
     * MIME content type.
     */
    @Column(name = "content_type", nullable = false, length = 128)
    private String contentType;

    /**
     * Image size in bytes.
     */
    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    /**
     * Checksum (SHA-256 recommended).
     */
    @Column(name = "checksum", length = 128)
    private String checksum;

    /* ============================================================
       Inline rendering
       ============================================================ */

    /**
     * Email Content-ID (CID) for inline embedding.
     * Example: <img src="cid:logo_cid">
     */
    @Column(name = "content_id", length = 255)
    private String contentId;

    /**
     * Public URL (for Telegram and web preview).
     */
    @Column(name = "public_url", length = 2048)
    private String publicUrl;

    /* ============================================================
       Storage
       ============================================================ */

    /**
     * Storage provider.
     * S3 / MINIO / FS / DB
     */
    @Column(name = "storage_provider", nullable = false, length = 64)
    private String storageProvider;

    /**
     * Storage key / path.
     */
    @Column(name = "storage_key", nullable = false, length = 1024)
    private String storageKey;

    /* ============================================================
       Flags
       ============================================================ */

    /**
     * Is image active.
     */
    @Column(name = "active", nullable = false)
    private boolean active;

    /* ============================================================
       Audit
       ============================================================ */

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "created_by")
    private UUID createdBy;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @Column(name = "updated_by")
    private UUID updatedBy;

    /* ============================================================
       Lifecycle hooks
       ============================================================ */

    @PrePersist
    protected void onCreate() {
        this.createdAt = OffsetDateTime.now();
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

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }
}