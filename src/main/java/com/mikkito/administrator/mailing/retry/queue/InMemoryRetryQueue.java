package com.mikkito.administrator.mailing.retry.queue;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

/**
 * In-memory retry queue.
 * Production replacement: Redis / Kafka / SQS / RabbitMQ.
 */
@Component
public class InMemoryRetryQueue implements RetryQueue {

    private final Queue<RetryTask> queue = new ConcurrentLinkedQueue<>();

    @Override
    public void enqueue(RetryTask task) {
        queue.add(task);
    }

    @Override
    public List<RetryTask> pollReady() {
        OffsetDateTime now = OffsetDateTime.now();

        List<RetryTask> ready = queue.stream()
            .filter(t -> !t.getScheduledAt().isAfter(now))
            .collect(Collectors.toList());

        // remove polled
        ready.forEach(queue::remove);

        return ready;
    }
}