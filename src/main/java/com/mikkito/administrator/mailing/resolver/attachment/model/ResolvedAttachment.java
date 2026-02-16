package com.mikkito.administrator.mailing.resolver.attachment.model;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResolvedAttachment {

    private UUID id;

    private String filename;
    private String contentType;
    private Long fileSize;

    /* =========================
       Storage binding
       ========================= */

    private String storageProvider;
    private String storageKey;

    /* =========================
       Delivery access
       ========================= */

    private String publicUrl;

    private String checksum;
}