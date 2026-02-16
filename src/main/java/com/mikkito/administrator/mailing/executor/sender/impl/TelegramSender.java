package com.mikkito.administrator.mailing.executor.sender.impl;

import org.springframework.stereotype.Component;

import com.mikkito.administrator.mailing.executor.delivery.model.DeliveryJob;
import com.mikkito.administrator.mailing.executor.sender.Sender;
import com.mikkito.administrator.mailing.executor.sender.model.SendResult;
import com.mikkito.administrator.mailing.executor.sender.model.SendStatus;

@Component("TELEGRAM")
public class TelegramSender implements Sender {

    @Override
    public SendResult send(DeliveryJob job) {
        // Telegram Bot API integration
        return SendResult.builder()
            .status(SendStatus.SUCCESS)
            .build();
    }
}