package com.mikkito.administrator.service;

import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import com.mikkito.administrator.dto.UserFilterDto;
import com.mikkito.administrator.entity.User;
import com.mikkito.administrator.repository.UserRepository;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserExportServiceImpl implements UserExportService {

    private final UserRepository userRepository;

    @Override
    public byte[] exportUsers(UserFilterDto filter) {

        List<User> users = userRepository.findAll(
                UserSpecifications.byFilter(filter)
        );

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Users");

            createHeader(sheet);
            fillRows(sheet, users);

            autoSize(sheet, 14);

            workbook.write(out);
            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Failed to export users to XLSX", e);
        }
    }
    
    
    // Help function
    private void createHeader(Sheet sheet) {

        Row header = sheet.createRow(0);

        String[] columns = {
                "ФИО",
                "Email",
                "Роль",
                "Направление",
                //"Поток",
                //"Куратор",
                //"Статус обучения",
                "TG Name",
                "TG ID",
                "Телефон",
                //"Согласие ПД",
                "Заявка отозвана",
                "Дата создания",
                "Дата обновления"
        };

        CellStyle style = sheet.getWorkbook().createCellStyle();
        Font font = sheet.getWorkbook().createFont();
        font.setBold(true);
        style.setFont(font);

        for (int i = 0; i < columns.length; i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(style);
        }
    }
    
    private void fillRows(Sheet sheet, List<User> users) {

        int rowIdx = 1;

        for (User user : users) {

            Row row = sheet.createRow(rowIdx++);

            row.createCell(0).setCellValue(user.getFullName());
            row.createCell(1).setCellValue(user.getEmail());
            row.createCell(2).setCellValue(user.getRole().name());
            row.createCell(3).setCellValue(user.getDirection());
            //row.createCell(4).setCellValue(user.getFlow());
            //row.createCell(5).setCellValue(
            //        user.getTutor() != null ? user.getTutor().getFullName() : ""
            //);
           // row.createCell(6).setCellValue(user.getStudyStatus().name());
            row.createCell(4).setCellValue(user.getTgName());
            row.createCell(5).setCellValue(
                    user.getTgId() != null ? user.getTgId() : 0
            );
            row.createCell(6).setCellValue(user.getPhoneNumber());
            //row.createCell(10).setCellValue(user.isPdConsent());
            row.createCell(7).setCellValue(user.isApplicationRevoked());
            row.createCell(8).setCellValue(user.getCreatedAt().toString());
            row.createCell(9).setCellValue(user.getUpdatedAt().toString());
        }
    }
    
    private void autoSize(Sheet sheet, int columns) {
        for (int i = 0; i < columns; i++) {
            sheet.autoSizeColumn(i);
        }
    }
}