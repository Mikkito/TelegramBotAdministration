package com.mikkito.administrator.mailing.resolver.strategy;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mikkito.administrator.entity.User;
import com.mikkito.administrator.mailing.domain.entity.RecipientRule;
import com.mikkito.administrator.mailing.domain.enums.RecipientRuleType;
import com.mikkito.administrator.mailing.executor.model.RecipientTarget;
import com.mikkito.administrator.mailing.resolver.recipient.RecipientTargetMapper;
import com.mikkito.administrator.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CuratorRecipientStrategy implements RecipientStrategy {

    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Override
    public RecipientRuleType getType() {
        return RecipientRuleType.BY_CURATOR;
    }

    @Override
    public List<RecipientTarget> resolve(RecipientRule rule) {
        UUID curatorId = getParam(rule, "curatorId", UUID.class);
        List<User> users = userRepository.findByCuratorId(curatorId);
        return users.stream()
                .map(RecipientTargetMapper::map)
                .toList();
    }

    private <T> T getParam(RecipientRule rule, String key, Class<T> type) {
        try {
            JsonNode node = objectMapper.readTree(rule.getParams()).get(key);
            return objectMapper.treeToValue(node, type);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid param: " + key, e);
        }
    }
}