package com.mikkito.administrator.mailing.executor.delivery;

import java.util.List;

import com.mikkito.administrator.mailing.builder.model.MessageContent;

import com.mikkito.administrator.mailing.domain.entity.Mailing;
import com.mikkito.administrator.mailing.executor.delivery.model.DeliveryJob;
import com.mikkito.administrator.mailing.executor.model.RecipientTarget;
import com.mikkito.administrator.mailing.resolver.attachment.model.ResolvedAttachment;

/**
 * Builds delivery jobs from prepared message content.
 */
public interface DeliveryJobBuilder {

    /**
     * Build delivery jobs.
     *
     * @param mailing mailing entity
     * @param recipients resolved recipients
     * @param contents built contents
     * @param attachments resolved attachments
     * @return delivery jobs
     */
    List<DeliveryJob> build(
        Mailing mailing,
        List<RecipientTarget> recipients,
        List<MessageContent> contents,
        List<ResolvedAttachment> attachments
    );
}