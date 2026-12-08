package com.tyshko.domain.model.event

import com.tyshko.domain.model.common.GeoPoint
import com.tyshko.domain.model.enums.EventStatus
import com.tyshko.domain.model.enums.SportType
import java.time.Instant

data class EventMapPoint(
    val id: Long,
    val title: String,
    val sportType: SportType,
    val status: EventStatus,
    val location: GeoPoint,
    val startTime: Instant
)
