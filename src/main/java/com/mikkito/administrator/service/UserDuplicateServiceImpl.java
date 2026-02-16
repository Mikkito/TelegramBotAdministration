package com.mikkito.administrator.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.mikkito.administrator.entity.User;
import com.mikkito.administrator.entity.UserDuplicateException;
import com.mikkito.administrator.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class UserDuplicateServiceImpl implements UserDuplicateService {

    private final UserRepository userRepository;

    @Override
    public void checkDuplicate(String email, Long tgId, String phone) {

        userRepository.findDuplicate(email, tgId, phone)
                .ifPresent(user -> {
                    throw new UserDuplicateException(
                            buildMessage(user, email, tgId, phone)
                    );
                });
    }

    @Override
    public void checkDuplicate(User user) {
        checkDuplicate(
                user.getEmail(),
                user.getTgId(),
                user.getPhoneNumber()
        );
    }

    private String buildMessage(
            User user,
            String email,
            Long tgId,
            String phone
    ) {

        if (email != null && email.equals(user.getEmail())) {
            return "User with this email already exists";
        }
        if (tgId != null && tgId.equals(user.getTgId())) {
            return "User with this Telegram ID already exists";
        }
        if (phone != null && phone.equals(user.getPhoneNumber())) {
            return "User with this phone number already exists";
        }
        return "User duplicate detected";
    }
}