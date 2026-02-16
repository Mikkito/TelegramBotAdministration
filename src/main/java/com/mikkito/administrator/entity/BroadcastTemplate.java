package com.mikkito.administrator.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.GeneratedValue;
import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "broadcast_templates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BroadcastTemplate {

    @Id
    @GeneratedValue
    private UUID id;

    private String name;
    private String subject;

    @Lob
    private String body;
}