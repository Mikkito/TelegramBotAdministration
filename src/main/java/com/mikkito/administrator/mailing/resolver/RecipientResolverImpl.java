package com.mikkito.administrator.mailing.resolver;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

import com.mikkito.administrator.mailing.domain.entity.Mailing;
import com.mikkito.administrator.mailing.domain.entity.RecipientRule;
import com.mikkito.administrator.mailing.domain.enums.RecipientRuleType;
import com.mikkito.administrator.mailing.executor.model.RecipientTarget;
import com.mikkito.administrator.mailing.resolver.strategy.RecipientStrategy;

import jakarta.annotation.PostConstruct;

/**
 * Recipient resolving engine.
 *
 * Execution-layer pipeline component.
 */
@Component
@RequiredArgsConstructor
public class RecipientResolverImpl implements RecipientResolver {

    private final List<RecipientStrategy> strategies;

    private Map<RecipientRuleType, RecipientStrategy> registry;

    @PostConstruct
    public void init() {
        registry = strategies.stream()
            .collect(Collectors.toMap(
                RecipientStrategy::getType,
                s -> s
            ));
    }

    @Override
    public List<RecipientTarget> resolve(Mailing mailing) {

        RecipientRule rule = mailing.getRecipientRule();

        RecipientStrategy strategy = registry.get(rule.getType());

        if (strategy == null) {
            throw new IllegalStateException(
                "No strategy for rule type: " + rule.getType()
            );
        }

        return strategy.resolve(rule);
    }
}