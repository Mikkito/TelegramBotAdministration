package com.mikkito.administrator.mailing.domain.entity;

import com.mikkito.administrator.mailing.domain.enums.RecipientRuleType;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Recipient rule entity.
 *
 * Defines rule-based recipient selection logic.
 *
 * Supports dynamic rule types:
 * - BY_ROLE
 * - BY_DIRECTION
 * - BY_USER_LIST
 * - BY_CURATOR
 * - BY_HACKATHON
 * - ALL_USERS
 * - CUSTOM_QUERY (future extension)
 *
 * Rule parameters are stored as JSON to provide flexibility and extensibility.
 */
@Entity
@Table(
        name = "recipient_rules",
        indexes = {
                @Index(name = "idx_recipient_rule_type", columnList = "type"),
                @Index(name = "idx_recipient_rule_active", columnList = "active")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecipientRule {

    /* ============================================================
       Identity
       ============================================================ */

    /**
     * Unique rule identifier.
     */
    @Id
    @GeneratedValue
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    /* ============================================================
       Rule definition
       ============================================================ */

    /**
     * Rule type.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 64)
    private RecipientRuleType type;

    /**
     * Rule parameters in JSON format.
     *
     * Examples:
     * { "role": "STUDENT" }
     * { "directionId": "uuid" }
     * { "userIds": ["uuid1","uuid2"] }
     * { "curatorId": "uuid" }
     * { "hackathonId": "uuid" }
     */
    @Lob
    @Column(name = "params", nullable = false)
    private String params;

    /**
     * Rule active flag.
     */
    @Column(name = "active", nullable = false)
    private boolean active;

    /* ============================================================
       Relations
       ============================================================ */

    /**
     * Back-reference to mailing.
     */
    @OneToOne(mappedBy = "recipientRule", fetch = FetchType.LAZY)
    private Mailing mailing;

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