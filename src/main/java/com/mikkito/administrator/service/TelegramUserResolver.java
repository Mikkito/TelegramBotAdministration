package com.mikkito.administrator.service;

import java.util.Optional;

import com.mikkito.administrator.dto.TelegramUserData;
import com.mikkito.administrator.entity.User;

public interface TelegramUserResolver {

    Optional<User> resolve(TelegramUserData telegramUser);
}