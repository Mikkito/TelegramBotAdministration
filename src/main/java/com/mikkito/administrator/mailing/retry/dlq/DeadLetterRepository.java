package com.mikkito.administrator.mailing.retry.dlq;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DeadLetterRepository extends JpaRepository<DeadLetterRecord, UUID> {
}