package com.mikkito.administrator.mailing.executor.sender;

import com.mikkito.administrator.mailing.executor.delivery.model.DeliveryJob;
import com.mikkito.administrator.mailing.executor.sender.model.SendResult;

/**
 * Channel sender contract.
 */
public interface Sender {

    SendResult send(DeliveryJob job);

}