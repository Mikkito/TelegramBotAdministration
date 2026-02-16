package com.mikkito.administrator.mailing.delivery.repository;

import java.util.*;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mikkito.administrator.mailing.delivery.entity.DeliveryRecord;
import com.mikkito.administrator.mailing.delivery.enums.DeliveryStatus;
import com.mikkito.administrator.mailing.domain.enums.DeliveryChannel;

public interface DeliveryRecordRepository
        extends JpaRepository<DeliveryRecord, UUID> {

    Optional<DeliveryRecord> findByMailingIdAndUserIdAndChannel(
        UUID mailingId,
        UUID userId,
        DeliveryChannel channel
    );

    List<DeliveryRecord> findByStatus(DeliveryStatus status);
}