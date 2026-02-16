package com.mikkito.administrator.mailing.domain.enums;

/**
 * Mailing type.
 */
public enum MailingType {

    /**
     * Instant send.
     */
    INSTANT,
    
    /**
     * 
     */
    
    RECURRING,

    /**
     * Scheduled send.
     */
    SCHEDULED,

    /**
     * Recurring campaign (cron-based).
     */
    CAMPAIGN
}