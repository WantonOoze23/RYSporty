package com.tyshko.domain.model.enums

/** Relation of the current user to the profile owner. */
enum class RelationStatus {
    SELF,
    FRIENDS,
    REQUEST_SENT,
    REQUEST_RECEIVED,
    NONE
}
