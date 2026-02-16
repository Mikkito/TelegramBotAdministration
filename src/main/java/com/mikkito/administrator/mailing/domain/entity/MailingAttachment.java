package com.mikkito.administrator.mailing.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Mailing attachment entity.
 *
 * Represents file attachment that can be linked to:
 * - Mailing (specific mailing instance)
 * - MailingTemplate (default template attachment)
 *
 * Storage-agnostic design:
 * - supports S3 / MinIO / FS / DB storage
 * - stores only metadata and storage reference
 *
 * Used for:
 * - documents
 * - PDFs
 * - archives
 * - any binary content
 */
@Entity
@Table(
        name = "mailing_attachments",
        indexes = {
                @Index(name = "idx_attachment_mailing", columnList = "mailing_id"),
                @Index(name = "idx_attachment_template", columnList = "template_id"),
                @Index(name = "idx_attachment_storage_key", columnList = "storage_key"),
                @Index(name = "idx_attachment_checksum", columnList = "checksum")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MailingAttachment {

    /* ============================================================
       Identity
       ============================================================ */

    /**
     * Unique attachment identifier.
     */
    @Id
    @GeneratedValue
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    /* ============================================================
       Relations
       ============================================================ */

    /**
     * Mailing reference (if attachment is bound to specific mailing).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mailing_id")
    private Mailing mailing;

    /**
     * Template reference (if attachment is default template attachment).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id")
    private MailingTemplate template;

    /* ============================================================
       File metadata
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
     * File size in bytes.
     */
    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    /**
     * File checksum (SHA-256 recommended).
     */
    @Column(name = "checksum", length = 128)
    private String checksum;

    /* ============================================================
       Storage
       ============================================================ */

    /**
     * Storage provider type.
     * Examples: S3, MINIO, FS, DB
     */
    @Column(name = "storage_provider", nullable = false, length = 64)
    private String storageProvider;

    /**
     * Storage key / path / object id.
     */
    @Column(name = "storage_key", nullable = false, length = 1024)
    private String storageKey;

    /**
     * Public URL (optional, for direct access).
     */
    @Column(name = "public_url", length = 2048)
    private String publicUrl;

    /* ============================================================
       Flags
       ============================================================ */

    /**
     * Is attachment active.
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