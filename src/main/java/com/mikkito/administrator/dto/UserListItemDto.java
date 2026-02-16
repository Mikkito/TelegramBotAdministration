package com.mikkito.administrator.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.mikkito.administrator.entity.UserRole;

public record UserListItemDto(
        UUID id,
        String fullName,
        String email,
        UserRole role,
        String direction,
        String tgName,
        Long tgId,
        boolean applicationRevoked,
        OffsetDateTime activeAt
) {}