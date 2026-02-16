package com.mikkito.administrator.mailing.builder;

import java.util.List;

import com.mikkito.administrator.mailing.builder.model.MessageContent;
import com.mikkito.administrator.mailing.resolver.template.model.RenderedMessage;
import com.mikkito.administrator.mailing.domain.entity.Mailing;

/**
 * Builds final message content.
 *
 * Execution-layer pipeline stage.
 */
public interface ContentBuilder {

    /**
     * Build final content payloads.
     *
     * @param mailing mailing entity
     * @param renderedMessages rendered templates
     * @return built message content
     */
    List<MessageContent> build(
        Mailing mailing,
        List<RenderedMessage> renderedMessages
    );
}