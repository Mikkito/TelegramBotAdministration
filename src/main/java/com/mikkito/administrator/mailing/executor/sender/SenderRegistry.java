package com.mikkito.administrator.mailing.executor.sender;

import com.mikkito.administrator.mailing.domain.enums.DeliveryChannel;

/**
 * Sender registry by channel.
 */
public interface SenderRegistry {

    Sender getSender(DeliveryChannel channel);

}