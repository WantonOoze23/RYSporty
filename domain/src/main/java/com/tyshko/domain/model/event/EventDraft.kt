package com.tyshko.domain.model.event

import com.tyshko.domain.model.common.GeoPoint
import com.tyshko.domain.model.enums.DifficultyLevel
import com.tyshko.domain.model.enums.EventEnvironment
import com.tyshko.domain.model.enums.SportType
import java.time.Instant

data class EventDraft(
    val title: String,
    val description: String,
    val sportType: SportType,
    val environment: EventEnvironment,
    val difficulty: DifficultyLevel,
    val startTime: Instant,
    val durationMinutes: Int,
    val location: GeoPoint,
    /** Free-text hint (e.g. "near the fountain"), may be prefilled by the geocoder. */
    val address: String?,
    val minAge: Int?,
    val maxAge: Int?,
    val maxParticipants: Int?
)
