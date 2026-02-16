package com.mikkito.administrator.mailing.resolver.template;

import java.util.Map;

/**
 * Template rendering engine abstraction.
 */
public interface TemplateRenderer {

    /**
     * Render template with variables.
     *
     * @param template template string
     * @param variables variables map
     * @return rendered content
     */
    String render(String template, Map<String, Object> variables);
}