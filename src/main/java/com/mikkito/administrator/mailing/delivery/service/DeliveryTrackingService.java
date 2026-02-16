package com.mikkito.administrator.mailing.delivery.service;

import com.mikkito.administrator.mailing.delivery.entity.*;
import com.mikkito.administrator.mailing.executor.delivery.model.DeliveryJob;
import com.mikkito.administrator.mailing.executor.sender.model.SendResult;


/**
 * Delivery tracking and persistence service.
 */
public interface DeliveryTrackingService {

    /**
     * Initialize delivery record (idempotent).
     */
    DeliveryRecord initRecord(DeliveryJob job);

    /**
     * Mark record as scheduled.
     */
    void markScheduled(DeliveryRecord record);

    /**
     * Start delivery attempt.
     */
    DeliveryAttempt startAttempt(DeliveryRecord record);

    /**
     * Complete successful attempt.
     */
    void completeSuccess(
        DeliveryRecord record,
        DeliveryAttempt attempt,
        SendResult result
    );

    /**
     * Complete failed attempt.
     */
    void completeFailure(
        DeliveryRecord record,
        DeliveryAttempt attempt,
        SendResult result
    );

    /**
     * Mark record as dead (DLQ).
     */
    void markDead(DeliveryRecord record, String reason);
}