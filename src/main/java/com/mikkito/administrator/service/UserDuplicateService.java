package com.mikkito.administrator.service;

import com.mikkito.administrator.entity.User;

public interface UserDuplicateService {

    void checkDuplicate(
            String email,
            Long tgId,
            String phone
    );

    void checkDuplicate(User user);
}