package com.mikkito.administrator.service;

import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.apache.poi.ss.usermodel.*;

import com.mikkito.administrator.dto.UserImportError;
import com.mikkito.administrator.dto.UserImportPreview;
import com.mikkito.administrator.dto.UserImportResult;
import com.mikkito.administrator.dto.UserImportRow;
import com.mikkito.administrator.entity.ImportMode;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserImportServiceImpl implements UserImportService {

    private final UserService userService;
    private final UserDuplicateService duplicateService;
    private final Validator validator;

    @Override
    public UserImportResult importUsers(MultipartFile file) {

        List<UserImportError> errors = new ArrayList<>();
        List<UserImportPreview> preview = new ArrayList<>();
        int success = 0;
        int total = 0;
        
        try (InputStream is = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(is)) {

            Sheet sheet = workbook.getSheetAt(0);
          
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                total++;
            	Row row = sheet.getRow(i);
                if (row == null) continue;

                try {
                    UserImportRow dto = mapRow(row);

                    validate(dto, i);

                    duplicateService.checkDuplicate(
                            dto.getEmail(),
                            dto.getTgId(),
                            dto.getPhoneNumber()
                    );

                    userService.createFromImport(dto);
                    success++;

                } catch (Exception ex) {
                    errors.add(new UserImportError(
                            i + 1,
                            ex.getMessage()
                    ));
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to import XLSX file", e);
        }

        return new UserImportResult(
                total,
                success,
                errors.size(),
                errors,
                preview
        );
    }
    
    @Override
    public UserImportResult process(
            MultipartFile file,
            ImportMode mode
    ) {

        List<UserImportError> errors = new ArrayList<>();
        List<UserImportPreview> preview = new ArrayList<>();

        int success = 0;
        int total = 0;

        try (InputStream is = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(is)) {

            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                total++;
                Row row = sheet.getRow(i);

                if (row == null) continue;

                try {
                    UserImportRow dto = mapRow(row);

                    validate(dto, i);

                    duplicateService.checkDuplicate(
                            dto.getEmail(),
                            dto.getTgId(),
                            dto.getPhoneNumber()
                    );

                    if (mode == ImportMode.COMMIT) {
                        userService.createFromImport(dto);
                    }

                    success++;
                    preview.add(okPreview(i));

                } catch (Exception ex) {
                    errors.add(error(i, ex));
                    preview.add(badPreview(i, ex));
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to process XLSX", e);
        }

        return new UserImportResult(
                total,
                success,
                errors.size(),
                errors,
                preview
        );
    }
    
    private UserImportRow mapRow(Row row) {

        UserImportRow dto = new UserImportRow();

        dto.setFullName(getString(row, 0));
        dto.setEmail(getString(row, 1));
        dto.setRole(getString(row, 2));
        dto.setDirection(getString(row, 3));
        dto.setTgName(getString(row, 4));
        dto.setTgId(getLong(row, 5));
        dto.setPhoneNumber(getString(row, 6));

        return dto;
    }

    private String getString(Row row, int index) {
        Cell cell = row.getCell(index);
        return cell == null ? null : cell.getStringCellValue().trim();
    }

    private Long getLong(Row row, int index) {
        Cell cell = row.getCell(index);
        return cell == null ? null : (long) cell.getNumericCellValue();
    }
    
    //String validation
    private void validate(UserImportRow dto, int rowIndex) {

        var violations = validator.validate(dto);

        if (!violations.isEmpty()) {
            throw new IllegalArgumentException(
                    "Row " + (rowIndex + 1) + ": validation failed"
            );
        }
    }
    
    private UserImportPreview okPreview(int row) {
        UserImportPreview p = new UserImportPreview();
        p.setRowNumber(row + 1);
        p.setValid(true);
        return p;
    }

    private UserImportPreview badPreview(int row, Exception ex) {
        UserImportPreview p = new UserImportPreview();
        p.setRowNumber(row + 1);
        p.setValid(false);
        p.setError(ex.getMessage());
        return p;
    }

    private UserImportError error(int row, Exception ex) {
        return new UserImportError(row + 1, ex.getMessage());
    }
}