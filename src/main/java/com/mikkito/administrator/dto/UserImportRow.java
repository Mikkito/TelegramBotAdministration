package com.mikkito.administrator.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserImportRow {

    @NotBlank
    private String fullName;

    @Email
    private String email;

    private Long tgId;
    private String tgName;

    private String phoneNumber;

    @NotBlank
    private String role;

    private String direction;
}