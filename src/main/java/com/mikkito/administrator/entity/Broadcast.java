package com.mikkito.administrator.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "broadcast")
@Getter
@Setter
@AllArgsConstructor
public class Broadcast {

	@Id
    @GeneratedValue
    private UUID id;

    @Enumerated(EnumType.STRING)
    private BroadcastChannel channel;

    private String subject;

    @Lob
    private String body;

    @Lob
    private String recipientsQuery; // JSON

    @Enumerated(EnumType.STRING)
    private BroadcastStatus status;

    private OffsetDateTime scheduledAt;
    private OffsetDateTime createdAt;
}
