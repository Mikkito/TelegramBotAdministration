package com.mikkito.administrator.mapper;

import com.mikkito.administrator.dto.UserListItemDto;
import com.mikkito.administrator.entity.User;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserListItemDto toListItem(User user) {
        return new UserListItemDto(
                user.getId(),
                buildFullName(user),
                user.getEmail(),
                user.getRole(),
                user.getDirection(),
                user.getTgName(),
                user.getTgId(),
                user.isApplicationRevoked(),
                user.getActiveAt()
        );
    }

    private static String buildFullName(User user) {
        if (user.getMiddleName() == null || user.getMiddleName().isBlank()) {
            return user.getLastName() + " " + user.getFirstName();
        }
        return user.getLastName() + " " + user.getFirstName() + " " + user.getMiddleName();
    }
}