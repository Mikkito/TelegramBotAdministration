package com.mikkito.administrator.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mikkito.administrator.entity.TelegramMessage;

import java.util.UUID;

public interface TelegramMessageRepository
        extends JpaRepository<TelegramMessage, UUID> {
}