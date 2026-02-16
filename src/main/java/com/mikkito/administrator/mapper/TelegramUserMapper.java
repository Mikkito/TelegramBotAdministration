package com.mikkito.administrator.mapper;

import org.telegram.telegrambots.meta.api.objects.User;

import com.mikkito.administrator.dto.TelegramUserData;

public class TelegramUserMapper {

    public static TelegramUserData from(User tgUser) {

        TelegramUserData dto = new TelegramUserData();
        dto.setTgId(tgUser.getId());
        dto.setUsername(tgUser.getUserName());
        dto.setFirstName(tgUser.getFirstName());
        dto.setLastName(tgUser.getLastName());

        return dto;
    }
}