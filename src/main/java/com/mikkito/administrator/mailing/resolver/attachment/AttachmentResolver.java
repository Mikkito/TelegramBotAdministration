package com.mikkito.administrator.mailing.resolver.attachment;

import java.util.List;

import com.mikkito.administrator.mailing.builder.model.MessageContent;
import com.mikkito.administrator.mailing.resolver.attachment.model.ResolvedAttachmentBundle;

public interface AttachmentResolver {

    List<ResolvedAttachmentBundle> resolve(List<MessageContent> messages);
}