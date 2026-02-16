package com.mikkito.administrator.mailing.retry.engine;

import org.springframework.stereotype.Component;

import com.mikkito.administrator.mailing.retry.enums.RetryDecision;
import com.mikkito.administrator.mailing.retry.model.RetryContext;

@Component
public class DefaultRetryPolicy implements RetryPolicy {

    @Override
    public RetryDecision evaluate(RetryContext ctx) {

        if (ctx.getLastResult() == null) {
            return RetryDecision.RETRY;
        }

        switch (ctx.getLastResult().getStatus()) {
            case SUCCESS:
                return RetryDecision.FAIL; // no retry needed
            case RETRY:
                return ctx.getRetryCount() < ctx.getMaxRetries()
                        ? RetryDecision.RETRY
                        : RetryDecision.DEAD;
            case FAILED:
            default:
                return RetryDecision.DEAD;
        }
    }
}