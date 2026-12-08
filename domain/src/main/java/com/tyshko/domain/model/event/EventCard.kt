package com.tyshko.domain.model.event

import com.tyshko.domain.model.enums.DifficultyLevel
import com.tyshko.domain.model.enums.EventEnvironment
import com.tyshko.domain.model.enums.EventStatus
import com.tyshko.domain.model.enums.SportType
import java.time.Instant

data class EventCard(
    val id: Long,
    val title: String,
    val shortDescription: String,
    val sportType: SportType,
    val environment: EventEnvironment,
    val difficulty: DifficultyLevel,
    val startTime: Instant,
    val durationMinutes: Int,
    val address: String?,
    val status: EventStatus,
    val participantsCount: Int,
    val maxParticipants: Int?,
    /** Distance from the user in km; null if no location was sent. */
    val distanceKm: Double?,
    val coverPhotoUrl: String?,
    val isJoined: Boolean,
    val isBookmarked: Boolean
) {
    val endTime: Instant get() = startTime.plusSeconds(durationMinutes * 60L)

    /** Null when there is no participant limit. */
    val freeSpots: Int? get() = maxParticipants?.let { (it - participantsCount).coerceAtLeast(0) }

    fun canJoin(now: Instant = Instant.now()): Boolean =
        status == EventStatus.ACTIVE && !isJoined && startTime.isAfter(now)
}
