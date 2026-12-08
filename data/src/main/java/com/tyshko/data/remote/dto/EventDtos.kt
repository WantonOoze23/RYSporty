package com.tyshko.data.remote.dto

import com.tyshko.domain.model.enums.DifficultyLevel
import com.tyshko.domain.model.enums.EventEnvironment
import com.tyshko.domain.model.enums.EventStatus
import com.tyshko.domain.model.enums.ReportReason
import com.tyshko.domain.model.enums.SportType
import kotlinx.serialization.Serializable

@Serializable
data class EventRequest(
    val title: String,
    val description: String,
    val sportType: SportType,
    val environment: EventEnvironment,
    val difficulty: DifficultyLevel,
    val startTime: String,
    val durationMinutes: Int,
    val latitude: Double,
    val longitude: Double,
    val address: String? = null,
    val minAge: Int? = null,
    val maxAge: Int? = null,
    val maxParticipants: Int? = null
)

@Serializable
data class EventCardDto(
    val id: Long,
    val title: String,
    val shortDescription: String,
    val sportType: SportType,
    val environment: EventEnvironment,
    val difficulty: DifficultyLevel,
    val startTime: String,
    val durationMinutes: Int,
    val address: String? = null,
    val status: EventStatus,
    val participantsCount: Int,
    val maxParticipants: Int? = null,
    val distanceKm: Double? = null,
    val coverPhotoUrl: String? = null,
    val isJoined: Boolean,
    val isBookmarked: Boolean
)

@Serializable
data class EventPhotoDto(
    val id: Long,
    val imageUrl: String,
    val sortOrder: Int
)

@Serializable
data class WeatherDto(
    val temperature: Double,
    val weatherCode: Int,
    val updatedAt: String
)

@Serializable
data class EventDetailsDto(
    val id: Long,
    val title: String,
    val description: String,
    val sportType: SportType,
    val environment: EventEnvironment,
    val difficulty: DifficultyLevel,
    val startTime: String,
    val durationMinutes: Int,
    val latitude: Double,
    val longitude: Double,
    val address: String? = null,
    val minAge: Int? = null,
    val maxAge: Int? = null,
    val maxParticipants: Int? = null,
    val status: EventStatus,
    val participantsCount: Int,
    val photos: List<EventPhotoDto> = emptyList(),
    val weather: WeatherDto? = null,
    val creator: PublicUserDto,
    val participants: List<PublicUserDto> = emptyList(),
    val commentsCount: Long = 0,
    val distanceKm: Double? = null,
    val isJoined: Boolean,
    val isBookmarked: Boolean,
    val isCreator: Boolean,
    val canReview: Boolean,
    val createdAt: String
)

@Serializable
data class EventMapPointDto(
    val id: Long,
    val title: String,
    val sportType: SportType,
    val status: EventStatus,
    val latitude: Double,
    val longitude: Double,
    val startTime: String
)

@Serializable
data class ParticipationResponse(
    val eventId: Long,
    val isJoined: Boolean,
    val participantsCount: Int,
    val status: EventStatus
)

@Serializable
data class BookmarkResponse(
    val eventId: Long,
    val isBookmarked: Boolean
)

@Serializable
data class CommentDto(
    val id: Long,
    val content: String,
    val createdAt: String,
    val author: PublicUserDto,
    val canDelete: Boolean
)

@Serializable
data class CreateCommentRequest(
    val content: String
)

@Serializable
data class ReportRequest(
    val reason: ReportReason,
    val details: String? = null
)
