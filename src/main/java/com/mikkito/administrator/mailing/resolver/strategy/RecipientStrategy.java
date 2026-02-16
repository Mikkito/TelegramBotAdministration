package com.mikkito.administrator.mailing.resolver.strategy;

import java.util.List;

import com.mikkito.administrator.mailing.domain.entity.RecipientRule;
import com.mikkito.administrator.mailing.domain.enums.RecipientRuleType;
import com.mikkito.administrator.mailing.executor.model.RecipientTarget;

/**
 * Strategy for resolving recipients by rule type.
 */
public interface RecipientStrategy {

    /**
     * Rule type supported by strategy.
     */
    RecipientRuleType getType();

    /**
     * Resolve recipients.
     */
    List<RecipientTarget> resolve(RecipientRule rule);
}