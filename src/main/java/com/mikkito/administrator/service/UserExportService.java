package com.mikkito.administrator.service;

import com.mikkito.administrator.dto.UserFilterDto;

public interface UserExportService {

    byte[] exportUsers(UserFilterDto filter);
}
