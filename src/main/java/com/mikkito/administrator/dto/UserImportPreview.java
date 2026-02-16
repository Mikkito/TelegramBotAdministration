package com.mikkito.administrator.dto;

import lombok.Data;

@Data
public class UserImportPreview {

    private int rowNumber;
    private boolean valid;
    private String error;
}