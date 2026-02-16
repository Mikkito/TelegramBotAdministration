package com.mikkito.administrator.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.mikkito.administrator.dto.ChangeUserRoleRequest;
import com.mikkito.administrator.dto.CreateUserRequest;
import com.mikkito.administrator.dto.UserFilterDto;
import com.mikkito.administrator.dto.UserImportResult;
import com.mikkito.administrator.dto.UserListItemDto;
import com.mikkito.administrator.entity.ImportMode;
import com.mikkito.administrator.service.UserExportService;
import com.mikkito.administrator.service.UserImportService;
import com.mikkito.administrator.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserImportService userImportService;
    private final UserExportService userExportService;

    /**
     * Getting userlist with filters
     */
    @GetMapping
    public Page<UserListItemDto> getUsers(
            UserFilterDto filter,
            Pageable pageable
    ) {
        return userService.findUsers(filter, pageable);
    }

    /**
     * Add user
     */
    @PostMapping
    public UUID createUser(@Valid @RequestBody CreateUserRequest request) {
        return userService.createUser(request);
    }

    /**
     * Ручная смена роли пользователя
     */
    @PatchMapping("/{id}/role")
    public void changeUserRole(
            @PathVariable UUID id,
            @Valid @RequestBody ChangeUserRoleRequest request
    ) {
        userService.changeRole(id, request.role());
    }
    
    @PostMapping("/import")
    public ResponseEntity<UserImportResult> importUsers(
            @RequestParam("file") MultipartFile file
    ) {
        return ResponseEntity.ok(
                userImportService.importUsers(file)
        );
    }
    
    @PostMapping("/import/dry-run")
    public ResponseEntity<UserImportResult> dryRun(
            @RequestParam("file") MultipartFile file
    ) {
        return ResponseEntity.ok(
                userImportService.process(file, ImportMode.DRY_RUN)
        );
    }
    
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportUsers(UserFilterDto filter) {

        byte[] file = userExportService.exportUsers(filter);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                        "attachment; filename=users.xlsx")
                .contentType(
                        MediaType.parseMediaType(
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                        )
                )
                .body(file);
    }
}