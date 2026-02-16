package com.mikkito.administrator.mailing.executor.sender;

import java.util.List;

import com.mikkito.administrator.mailing.executor.delivery.model.DeliveryJob;

/**
 * Dispatches delivery jobs to channel senders.
 */
public interface SenderDispatcher {

    void dispatch(List<DeliveryJob> jobs);

}