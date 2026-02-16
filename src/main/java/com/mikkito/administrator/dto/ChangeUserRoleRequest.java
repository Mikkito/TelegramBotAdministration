package com.mikkito.administrator.dto;

import com.mikkito.administrator.entity.UserRole;

import jakarta.validation.constraints.NotNull;

public record ChangeUserRoleRequest(
		@NotNull(message = "role is required")
        UserRole role
) {}