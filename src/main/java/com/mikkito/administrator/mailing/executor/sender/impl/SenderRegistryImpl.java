package com.mikkito.administrator.mailing.executor.sender.impl;

import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import com.mikkito.administrator.mailing.domain.enums.DeliveryChannel;
import com.mikkito.administrator.mailing.executor.sender.Sender;
import com.mikkito.administrator.mailing.executor.sender.SenderRegistry;

/**
 * Default sender registry.
 */
@Component
@RequiredArgsConstructor
public class SenderRegistryImpl implements SenderRegistry {

    private final Map<String, Sender> senders;

    @Override
    public Sender getSender(DeliveryChannel channel) {
        return senders.get(channel.name());
    }
}