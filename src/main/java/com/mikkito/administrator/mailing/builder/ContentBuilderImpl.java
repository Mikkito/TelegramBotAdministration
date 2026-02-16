package com.mikkito.administrator.mailing.builder;

import java.util.List;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

import com.mikkito.administrator.mailing.builder.model.MessageContent;
import com.mikkito.administrator.mailing.domain.entity.Mailing;
import com.mikkito.administrator.mailing.resolver.template.model.RenderedMessage;

/**
 * Message content assembler.
 *
 * Pipeline stage:
 * RenderedMessage → MessageContent
 */
@Component
@RequiredArgsConstructor
public class ContentBuilderImpl implements ContentBuilder {

    @Override
    public List<MessageContent> build(
        Mailing mailing,
        List<RenderedMessage> renderedMessages
    ) {

        return renderedMessages.stream()
            .map(msg -> buildOne(mailing, msg))
            .collect(Collectors.toList());
    }

    private MessageContent buildOne(
        Mailing mailing,
        RenderedMessage msg
    ) {

        return MessageContent.builder()
            .userId(msg.getUserId())

            // text
            .subject(msg.getSubject())
            .text(msg.getTextContent())
            .html(msg.getHtmlContent())
            .telegram(msg.getTelegramContent())

            // visuals
            .images(mailing.getImages())

            // attachments
            .attachments(mailing.getAttachments())

            // channel hint
            .channel(mailing.getChannel().name())

            .build();
    }
}