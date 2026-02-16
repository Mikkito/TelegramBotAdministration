package com.mikkito.administrator.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mikkito.administrator.dto.TelegramUserData;
import com.mikkito.administrator.entity.User;
import com.mikkito.administrator.repository.UserRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TelegramUserResolverImpl implements TelegramUserResolver {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public Optional<User> resolve(TelegramUserData tg) {

        // 1. Пробуем найти по tg_id
        if (tg.getTgId() != null) {
            Optional<User> byTgId = userRepository.findByTgId(tg.getTgId());
            if (byTgId.isPresent()) {
                updateTelegramFields(byTgId.get(), tg);
                return byTgId;
            }
        }

        // Пробуем найти по tg_name  ПРИМ. нужно реализовать TgName
        if (tg.getUsername() != null) {
            Optional<User> byUsername = userRepository.findByTgName(tg.getUsername());
            if (byUsername.isPresent()) {
                bindTelegram(byUsername.get(), tg);
                return byUsername;
            }
        }

        return Optional.empty();
    }
    
    private void bindTelegram(User user, TelegramUserData tg) {
        user.setTgId(tg.getTgId());
        updateTelegramFields(user, tg);
    }

    private void updateTelegramFields(User user, TelegramUserData tg) {
        user.setTgName(tg.getUsername());
    }
}