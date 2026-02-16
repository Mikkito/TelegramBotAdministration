package com.mikkito.administrator.mailing.retry.engine;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.mikkito.administrator.mailing.retry.enums.RetryDecision;
import com.mikkito.administrator.mailing.retry.model.RetryContext;

@Service
@RequiredArgsConstructor
public class RetryEngine {

    private final RetryPolicy retryPolicy;

    public RetryDecision decide(RetryContext context) {
        return retryPolicy.evaluate(context);
    }
}