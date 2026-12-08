package com.tyshko.domain.model.event

import com.tyshko.domain.model.enums.EventStatus

data class Participation(
    val eventId: Long,
    val isJoined: Boolean,
    val participantsCount: Int,
    val status: EventStatus
)
