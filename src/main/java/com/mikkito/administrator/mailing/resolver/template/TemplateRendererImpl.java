package com.mikkito.administrator.mailing.resolver.template;

import java.util.Map;

import org.springframework.stereotype.Component;

/**
 * Simple variable substitution renderer.
 *
 * Syntax: {{variable}}
 */
@Component
public class TemplateRendererImpl implements TemplateRenderer {

    @Override
    public String render(String template, Map<String, Object> variables) {
        if (template == null) return null;

        String result = template;

        for (Map.Entry<String, Object> e : variables.entrySet()) {
            result = result.replace(
                "{{" + e.getKey() + "}}",
                String.valueOf(e.getValue())
            );
        }

        return result;
    }
}