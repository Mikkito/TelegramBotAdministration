package com.mikkito.administrator.service;

import com.mikkito.administrator.dto.UserImportResult;
import com.mikkito.administrator.entity.ImportMode;

import org.springframework.web.multipart.MultipartFile;

public interface UserImportService {

    UserImportResult importUsers(MultipartFile file);
    
    UserImportResult process(
            MultipartFile file,
            ImportMode mode
    );
    
}