package com.mikkito.administrator.entity;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Index;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "users",
    indexes = {
        @Index(name = "idx_users_email", columnList = "email"),
        @Index(name = "idx_users_role", columnList = "role"),
        @Index(name = "idx_users_tg_id", columnList = "tg_id"),
        @Index(name = "idx_users_phone", columnList = "phone_number"),
        @Index(name = "idx_users_direction", columnList = "direction"),
        @Index(name = "idx_users_application_revoked", columnList = "application_revoked"),
        @Index(name = "idx_users_active_at", columnList = "active_at")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false)
    private String firstName;

    private String middleName;

    private String email;
    
    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "tg_name")
    private String tgName;

    @Column(name = "tg_id")
    private Long tgId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    private String direction;

    @Column(name = "application_revoked", nullable = false)
    private boolean applicationRevoked;

    @Column(name = "active_at")
    private OffsetDateTime activeAt;

    @Column(nullable = false)
    private OffsetDateTime createdAt;

    @Column(nullable = false)
    private OffsetDateTime updatedAt;
    
    public String getFullName() {
    	if (middleName == null || middleName.isBlank()) {
            return lastName + " " + firstName;
        }
        return lastName + " " + firstName + " " + middleName;
    }
}
