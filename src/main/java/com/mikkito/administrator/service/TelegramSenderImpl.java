package com.mikkito.administrator.service;


import com.mikkito.administrator.entity.TelegramMessage;
import com.mikkito.administrator.entity.TelegramMessageStatus;
import com.mikkito.administrator.entity.User;
import com.mikkito.administrator.repository.TelegramMessageRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.bots.AbsSender;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class TelegramSenderImpl implements TelegramSender {

    private final AbsSender telegramBot;
    private final TelegramMessageRepository messageRepository;

    @Override
    public void send(User user, String text) {

        if (user.getTgId() == null) {
            throw new IllegalStateException("User has no telegram id");
        }

        TelegramMessage msg = new TelegramMessage();
        msg.setUser(user);
        msg.setTgId(user.getTgId());
        msg.setText(text);
        msg.setStatus(TelegramMessageStatus.PENDING);
        msg.setCreatedAt(OffsetDateTime.now());

        messageRepository.save(msg);

        try {
            SendMessage send = new SendMessage(
                    user.getTgId().toString(),
                    text
            );

            telegramBot.execute(send);

            msg.setStatus(TelegramMessageStatus.SENT);
            msg.setSentAt(OffsetDateTime.now());

        } catch (Exception ex) {
            msg.setStatus(TelegramMessageStatus.FAILED);
            msg.setError(ex.getMessage());
        }

        messageRepository.save(msg);
    }
}