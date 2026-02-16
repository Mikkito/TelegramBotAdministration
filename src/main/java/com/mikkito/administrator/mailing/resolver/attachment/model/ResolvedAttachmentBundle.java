package com.mikkito.administrator.mailing.resolver.attachment.model;

import java.util.List;
import java.util.UUID;

import com.mikkito.administrator.mailing.builder.model.MessageContent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResolvedAttachmentBundle {

    private UUID userId;
    private MessageContent content;
    private List<ResolvedAttachment> attachments;
}