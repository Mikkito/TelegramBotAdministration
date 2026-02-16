package com.mikkito.administrator.mailing.domain.enums;

/**
 * Mailing lifecycle statuses.
 *
 * Defines full business lifecycle of mailing execution.
 */
public enum MailingStatus {

    /**
     * Draft state.
     * Created but not ready to send.
     */
    DRAFT,
    /*
     *  Editable state
     *  
     */
    EDITABLE,
    
    /**
     * Ready for scheduling or sending.
     */
    READY,

    /**
     * Scheduled for future execution.
     */
    SCHEDULED,

    /**
     * Added to execution queue.
     */
    QUEUED,

    /**
     * Currently executing.
     */
    EXECUTING,

    /**
     * Successfully sent.
     */
    SENT,

    /**
     * Fully completed.
     */
    COMPLETED,

    /**
     * Execution failed.
     */
    FAILED,

    /**
     * Partially failed (some recipients failed).
     */
    PARTIAL_FAILED,

    /**
     * Retrying after failure.
     */
    RETRYING,

    /**
     * Cancelled manually.
     */
    CANCELLED;
    
    /**
     * Final states cannot be transitioned further.
     */
    public boolean isFinal() {
        return this == SENT
            || this == CANCELLED;
    }

    /**
     * States that allow retry.
     */
    public boolean isRetryable() {
        return this == FAILED;
    }

    /**
     * States that represent active execution.
     */
    public boolean isActive() {
        return this == QUEUED
            || this == EXECUTING
            || this == RETRYING;
    }
}