package com.mikkito.administrator.mailing.resolver.template;

import java.util.*;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

import com.mikkito.administrator.entity.User;
import com.mikkito.administrator.mailing.domain.entity.Mailing;
import com.mikkito.administrator.mailing.domain.entity.MailingTemplate;
import com.mikkito.administrator.mailing.resolver.template.model.RenderedMessage;

/**
 * Template resolution engine.
 *
 * Pipeline stage:
 * users → rendered messages
 */
@Component
@RequiredArgsConstructor
public class TemplateResolverImpl implements TemplateResolver {

    private final TemplateRenderer templateRenderer;

    @Override
    public List<RenderedMessage> resolve(Mailing mailing, List<User> users) {

        MailingTemplate template = mailing.getTemplate();

        return users.stream()
            .map(user -> renderForUser(template, mailing, user))
            .collect(Collectors.toList());
    }

    private RenderedMessage renderForUser(
        MailingTemplate template,
        Mailing mailing,
        User user
    ) {

        Map<String, Object> variables = buildVariables(mailing, user);

        String subject = templateRenderer.render(
            template.getSubject(),
            variables
        );

        String text = templateRenderer.render(
            template.getTextBody(),
            variables
        );

        String html = templateRenderer.render(
            template.getHtmlBody(),
            variables
        );

        String telegram = templateRenderer.render(
                template.getTelegramBody(),
                variables
            );

        return RenderedMessage.builder()
            .userId(user.getId())
            .subject(subject)
            .textContent(text)
            .htmlContent(html)
            .telegramContent(telegram)
            .build();
    }

    private Map<String, Object> buildVariables(
        Mailing mailing,
        User user
    ) {
        Map<String, Object> vars = new HashMap<>();

        // ===== user =====
        vars.put("user.id", user.getId());
        vars.put("user.name", user.getFullName());
        vars.put("user.email", user.getEmail());
        vars.put("user.role", user.getRole());

        // ===== mailing =====
        vars.put("mailing.id", mailing.getId());
        vars.put("mailing.title", mailing.getTitle());
        vars.put("mailing.type", mailing.getType().name());

        // ===== system =====
        vars.put("system.timestamp", System.currentTimeMillis());

        return vars;
    }
}