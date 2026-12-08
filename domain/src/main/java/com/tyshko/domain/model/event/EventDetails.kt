package com.tyshko.domain.model.event

import com.tyshko.domain.model.common.GeoPoint
import com.tyshko.domain.model.enums.DifficultyLevel
import com.tyshko.domain.model.enums.EventEnvironment
import com.tyshko.domain.model.enums.EventStatus
import com.tyshko.domain.model.enums.SportType
import com.tyshko.domain.model.user.UserShort
import java.time.Instant

data class EventDetails(
    val id: Long,
    val title: String,
    val description: String,
    val sportType: SportType,
    val environment: EventEnvironment,
    val difficulty: DifficultyLevel,
    val startTime: Instant,
    val durationMinutes: Int,
    /** Meeting / start point. */
    val location: GeoPoint,
    val address: String?,
    val minAge: Int?,
    val maxAge: Int?,
    val maxParticipants: Int?,
    val status: EventStatus,
    val participantsCount: Int,
    val photos: List<EventPhoto>,
    val weather: Weather?,
    val creator: UserShort,
    val participants: List<UserShort>,
    val commentsCount: Long,
    val distanceKm: Double?,
    val isJoined: Boolean,
    val isBookmarked: Boolean,
    val isCreator: Boolean,
    val canReview: Boolean,
    val createdAt: Instant
) {
    val endTime: Instant get() = startTime.plusSeconds(durationMinutes * 60L)

    val freeSpots: Int? get() = maxParticipants?.let { (it - participantsCount).coerceAtLeast(0) }

    val isClosed: Boolean get() = status == EventStatus.CANCELLED || status == EventStatus.COMPLETED

    fun canJoin(now: Instant = Instant.now()): Boolean =
        status == EventStatus.ACTIVE && !isJoined && startTime.isAfter(now)

    /** The organizer cannot leave, only cancel the event. */
    fun canLeave(): Boolean = isJoined && !isCreator && status != EventStatus.COMPLETED

    fun canEdit(): Boolean =
        isCreator && !isClosed && status != EventStatus.UNDER_REVIEW

    fun canReport(): Boolean = !isCreator && !isClosed

    fun isAgeAllowed(userAge: Int): Boolean =
        (minAge == null || userAge >= minAge) && (maxAge == null || userAge <= maxAge)
}
