package com.mikkito.administrator.mailing.executor.retry.builder;

import com.mikkito.administrator.mailing.delivery.entity.DeliveryAttempt;
import com.mikkito.administrator.mailing.delivery.entity.DeliveryRecord;
import com.mikkito.administrator.mailing.executor.retry.model.RetryContext;
import com.mikkito.administrator.mailing.executor.sender.model.SendResult;

public interface RetryContextBuilder {

    RetryContext build(
        DeliveryRecord record,
        DeliveryAttempt attempt,
        SendResult result
    );
}