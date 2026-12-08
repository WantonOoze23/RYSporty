package com.tyshko.domain.model.enums

enum class EventStatus {
    ACTIVE,

    /** Participant limit reached. */
    FULL,

    CANCELLED,
    COMPLETED,

    /** Hidden after reports; visible only to the organizer. */
    UNDER_REVIEW
}
