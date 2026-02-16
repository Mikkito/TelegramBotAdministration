package com.mikkito.administrator.mailing.retry.engine;

import com.mikkito.administrator.mailing.retry.enums.RetryDecision;
import com.mikkito.administrator.mailing.retry.model.RetryContext;

public interface RetryPolicy {

    RetryDecision evaluate(RetryContext context);
}