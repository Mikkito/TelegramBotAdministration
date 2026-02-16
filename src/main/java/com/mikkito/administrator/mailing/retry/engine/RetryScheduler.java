package com.mikkito.administrator.mailing.retry.engine;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RetryScheduler {

    public OffsetDateTime scheduleNext(int retryCount) {
        // exponential backoff
        long delaySeconds = (long) Math.pow(2, retryCount) * 10;
        return OffsetDateTime.now().plus(delaySeconds, ChronoUnit.SECONDS);
    }
}