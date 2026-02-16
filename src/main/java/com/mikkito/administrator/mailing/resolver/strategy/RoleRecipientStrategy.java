package com.mikkito.administrator.mailing.resolver.strategy;

import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

import com.mikkito.administrator.entity.User;
import com.mikkito.administrator.entity.UserRole;
import com.mikkito.administrator.mailing.domain.enums.RecipientRuleType;
import com.mikkito.administrator.mailing.executor.model.RecipientTarget;
import com.mikkito.administrator.mailing.domain.entity.RecipientRule;
import com.mikkito.administrator.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

@Component
@RequiredArgsConstructor
public class RoleRecipientStrategy implements RecipientStrategy {

    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Override
    public RecipientRuleType getType() {
        return RecipientRuleType.BY_ROLE;
    }

    @Override
    public List<RecipientTarget> resolve(RecipientRule rule) {
        UserRole role = getParam(rule, "role", UserRole.class);
        List<User> users = userRepository.findByRole(role);
        return users.stream().map(this::map).toList();
    }

    private <T> T getParam(RecipientRule rule, String key, Class<T> type) {
        try {
            JsonNode node = objectMapper.readTree(rule.getParams()).get(key);
            return objectMapper.treeToValue(node, type);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid param: " + key, e);
        }
    }
    
    private RecipientTarget map(User user) {
        return RecipientTarget.builder()
            .userId(user.getId())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .fullName(user.getFullName())
            .email(user.getEmail())
            .telegramId(user.getTgId())
            .build();
    }
}