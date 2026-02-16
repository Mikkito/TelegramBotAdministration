package com.mikkito.administrator.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.mikkito.administrator.dto.CreateUserRequest;
import com.mikkito.administrator.dto.UserFilterDto;
import com.mikkito.administrator.dto.UserImportRow;
import com.mikkito.administrator.dto.UserListItemDto;
import com.mikkito.administrator.entity.UserRole;

public interface UserService {

    Page<UserListItemDto> findUsers(
            UserFilterDto filter,
            Pageable pageable
    );

    UUID createUser(CreateUserRequest request);

    void changeRole(UUID userId, UserRole role);
    
    void createFromImport(UserImportRow dto);
}