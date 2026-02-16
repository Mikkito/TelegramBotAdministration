package com.mikkito.administrator.mailing.executor.sender.model;

/**
 * Delivery error classification.
 */
public enum DeliveryErrorType {
    TEMPORARY,   // retry
    PERMANENT,   // no retry
    AUTH,        // credentials
    RATE_LIMIT,  // throttle
    NETWORK,     // infra
    UNKNOWN
}