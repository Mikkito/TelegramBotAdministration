package com.mikkito.administrator.mailing.builder.model;

import java.util.List;
import java.util.UUID;

import com.mikkito.administrator.mailing.domain.entity.MailingAttachment;
import com.mikkito.administrator.mailing.domain.entity.MailingImage;

import lombok.*;

/**
 * Final assembled message content.
 *
 * Execution DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageContent {

    private UUID userId;

    /* =========================
       Textual content
       ========================= */

    private String subject;
    private String text;
    private String html;
    private String telegram;

    /* =========================
       Visual content
       ========================= */

	 private List<MailingImage> images;
	
	 /* =========================
	    Attachments (domain entities for now)
	    ========================= */
	
	 private List<MailingAttachment> attachments;


    /* =========================
       Channel hints
       ========================= */

    private String channel;
}