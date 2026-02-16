package com.mikkito.administrator.mailing.executor.retry.model;

import java.time.OffsetDateTime;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class RetryPlan {

    private RetryDecision decision;
    private OffsetDateTime nextRetryAt;
    private String reason;
}