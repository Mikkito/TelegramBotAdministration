package com.mikkito.administrator.service;

import com.mikkito.administrator.entity.User;

public interface TelegramSender {

    void send(User user, String text);
}