package com.mikkito.administrator.mailing.resolver.recipient;

import com.mikkito.administrator.entity.User;
import com.mikkito.administrator.mailing.executor.model.RecipientTarget;

/**
 * Maps User entity to RecipientTarget execution model.
 */
public final class RecipientTargetMapper {

    private RecipientTargetMapper() {}

    public static RecipientTarget map(User user) {
        return RecipientTarget.builder()
            .userId(user.getId())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .fullName(user.getFirstName() + " " + user.getLastName())
            .email(user.getEmail())
            .telegramId(user.getTgId())
            .build();
    }
}