package com.mikkito.administrator.mailing.executor.retry.policy;

import com.mikkito.administrator.mailing.delivery.entity.DeliveryRecord;
import com.mikkito.administrator.mailing.executor.retry.model.RetryPlan;
import com.mikkito.administrator.mailing.executor.sender.model.SendResult;

public interface RetryPolicyEngine {

    RetryPlan evaluate(
            DeliveryRecord record,
            SendResult result
    );
}