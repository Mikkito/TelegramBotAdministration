package com.mikkito.administrator.mailing.delivery.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mikkito.administrator.mailing.delivery.entity.DeliveryAttempt;
import com.mikkito.administrator.mailing.delivery.entity.DeliveryRecord;

public interface DeliveryAttemptRepository extends JpaRepository<DeliveryAttempt, UUID> {

    List<DeliveryAttempt> findByDeliveryRecord_Id(UUID recordId);
    List<DeliveryAttempt> findByDeliveryRecord(DeliveryRecord record);
}