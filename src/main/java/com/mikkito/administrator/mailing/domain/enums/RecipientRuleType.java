package com.mikkito.administrator.mailing.domain.enums;

/**
 * Recipient rule type.
 *
 * Defines recipient selection strategy.
 */
public enum RecipientRuleType {

    /**
     * Select by user role.
     * Params: { "role": "STUDENT" }
     */
    BY_ROLE,

    /**
     * Select by direction.
     * Params: { "directionId": "uuid" }
     */
    BY_DIRECTION,

    /**
     * Select by explicit user list.
     * Params: { "userIds": ["uuid1","uuid2"] }
     */
    BY_USER_LIST,

    /**
     * Select all users of a curator.
     * Params: { "curatorId": "uuid" }
     */
    BY_CURATOR,

    /**
     * Select hackathon participants.
     * Params: { "hackathonId": "uuid" }
     */
    BY_HACKATHON,

    /**
     * Select all users.
     * Params: {}
     */
    ALL_USERS,

    /**
     * Custom query rule (future extension).
     */
    CUSTOM_QUERY
}
