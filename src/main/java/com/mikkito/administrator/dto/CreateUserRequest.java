package com.mikkito.administrator.dto;

import com.mikkito.administrator.entity.UserRole;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
		@NotBlank(message = "lastName is required")
        @Size(max = 100)
        String lastName,

        @NotBlank(message = "firstName is required")
        @Size(max = 100)
        String firstName,

        @Size(max = 100)
        String middleName,

        @Email(message = "email must be valid")
        @Size(max = 255)
        String email,

        @Size(max = 20)
        String phoneNumber,

        @Size(max = 255)
        String tgName,

        Long tgId,

        @NotNull(message = "role is required")
        UserRole role,

        @Size(max = 255)
        String direction
) {}
