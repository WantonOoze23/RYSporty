package com.tyshko.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.tyshko.domain.model.enums.DifficultyLevel
import com.tyshko.domain.model.enums.EventEnvironment
import com.tyshko.domain.model.enums.EventStatus
import com.tyshko.domain.model.enums.SportType
import java.time.Instant

@Entity(tableName = "event_cards")
data class EventCardEntity(
    @PrimaryKey val id: Long,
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
    val distanceKm: Double?,
    val coverPhotoUrl: String?,
    val isJoined: Boolean,
    val isBookmarked: Boolean,
    val cachedAt: Instant
)
