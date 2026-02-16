package com.mikkito.administrator.dto;

import java.time.OffsetDateTime;

import com.mikkito.administrator.entity.UserRole;

public record UserFilterDto(
        String fio,
        String email,
        UserRole role,
        String tgName,
        Long tgId,
        String phoneNumber,
        String direction,
        Boolean applicationRevoked,
        OffsetDateTime date
) {}