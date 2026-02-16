package com.mikkito.administrator.dto;

import lombok.Data;

@Data
public class TelegramUserData {

    private Long tgId;
    private String username;
    private String firstName;
    private String lastName;
}