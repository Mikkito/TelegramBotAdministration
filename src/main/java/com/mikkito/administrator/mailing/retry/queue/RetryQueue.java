package com.mikkito.administrator.mailing.retry.queue;

import java.time.Instant;
import java.util.List;

/**
 * Production retry queue abstraction.
 *
 * Responsibilities:
 * - enqueue retry tasks with delayed execution
 * - fetch due tasks for workers
 * - provide atomic claim semantics
 *
 * Implementation expectations:
 * - Redis sorted set (delay queue)
 * - visibility timeout handled at worker level
 */
public interface RetryQueue {

    /**
     * Enqueue retry task for future execution.
     */
    void enqueue(RetryTask task);

    /**
     * Fetch tasks that are ready for execution.
     */
    List<RetryTask> pollDueTasks(int batchSize, Instant now);

}