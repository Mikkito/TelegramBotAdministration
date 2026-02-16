package com.mikkito.administrator.mailing.resolver;

import java.util.List;

import com.mikkito.administrator.mailing.domain.entity.Mailing;
import com.mikkito.administrator.mailing.executor.model.RecipientTarget;

/**
 * Resolves recipients for mailing execution.
 *
 * Execution-layer component.
 */
public interface RecipientResolver {

    /**
     * Resolve mailing recipients.
     *
     * @param mailing mailing entity
     * @return execution delivery targets
     */
    List<RecipientTarget> resolve(Mailing mailing);
}