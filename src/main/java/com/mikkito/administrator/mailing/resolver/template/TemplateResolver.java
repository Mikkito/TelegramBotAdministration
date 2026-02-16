package com.mikkito.administrator.mailing.resolver.template;

import java.util.List;

import com.mikkito.administrator.entity.User;
import com.mikkito.administrator.mailing.domain.entity.Mailing;
import com.mikkito.administrator.mailing.resolver.template.model.RenderedMessage;

/**
 * Resolves and renders mailing templates.
 *
 * Execution-layer pipeline stage.
 */
public interface TemplateResolver {

    /**
     * Render personalized messages for users.
     *
     * @param mailing mailing entity
     * @param users recipients
     * @return rendered messages
     */
    List<RenderedMessage> resolve(Mailing mailing, List<User> users);
}