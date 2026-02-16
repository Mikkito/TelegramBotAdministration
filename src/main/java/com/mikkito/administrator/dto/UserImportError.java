package com.mikkito.administrator.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserImportError {

    private int rowNumber;
    private String message;
}