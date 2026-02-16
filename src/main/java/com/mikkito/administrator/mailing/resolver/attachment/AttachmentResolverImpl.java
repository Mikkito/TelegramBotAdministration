package com.mikkito.administrator.mailing.resolver.attachment;

import java.util.List;

import org.springframework.stereotype.Component;

import com.mikkito.administrator.mailing.domain.entity.MailingAttachment;
import com.mikkito.administrator.mailing.builder.model.MessageContent;
import com.mikkito.administrator.mailing.resolver.attachment.model.ResolvedAttachment;
import com.mikkito.administrator.mailing.resolver.attachment.model.ResolvedAttachmentBundle;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AttachmentResolverImpl implements AttachmentResolver {

    @Override
    public List<ResolvedAttachmentBundle> resolve(List<MessageContent> messages) {

        return messages.stream()
            .map(msg -> {

                List<ResolvedAttachment> resolved = msg.getAttachments()
                    .stream()
                    .map(this::mapAttachment)
                    .toList();

                return ResolvedAttachmentBundle.builder()
                    .userId(msg.getUserId())
                    .content(msg)
                    .attachments(resolved)
                    .build();
            })
            .toList();
    }

    private ResolvedAttachment mapAttachment(MailingAttachment att) {
        return ResolvedAttachment.builder()
            .id(att.getId())
            .filename(att.getFileName())
            .contentType(att.getContentType())
            .fileSize(att.getFileSize())
            .checksum(att.getChecksum())
            .storageProvider(att.getStorageProvider())
            .storageKey(att.getStorageKey())
            .publicUrl(att.getPublicUrl())
            .build();
    }
}