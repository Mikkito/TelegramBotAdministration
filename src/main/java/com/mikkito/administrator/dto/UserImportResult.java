package com.mikkito.administrator.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class UserImportResult {

    private int totalRows;
    private int successCount;
    private int errorCount;

    private List<UserImportError> errors;
    private List<UserImportPreview> preview;
}