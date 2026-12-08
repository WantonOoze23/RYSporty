package com.tyshko.data.mapper

import com.tyshko.data.local.entity.EventCardEntity
import com.tyshko.domain.model.event.EventCard
import java.time.Instant

internal fun EventCard.toEntity(cachedAt: Instant = Instant.now()) = EventCardEntity(
    id = id,
    title = title,
    shortDescription = shortDescription,
    sportType = sportType,
    environment = environment,
    difficulty = difficulty,
    startTime = startTime,
    durationMinutes = durationMinutes,
    address = address,
    status = status,
    participantsCount = participantsCount,
    maxParticipants = maxParticipants,
    distanceKm = distanceKm,
    coverPhotoUrl = coverPhotoUrl,
    isJoined = isJoined,
    isBookmarked = isBookmarked,
    cachedAt = cachedAt
)

internal fun EventCardEntity.toDomain() = EventCard(
    id = id,
    title = title,
    shortDescription = shortDescription,
    sportType = sportType,
    environment = environment,
    difficulty = difficulty,
    startTime = startTime,
    durationMinutes = durationMinutes,
    address = address,
    status = status,
    participantsCount = participantsCount,
    maxParticipants = maxParticipants,
    distanceKm = distanceKm,
    coverPhotoUrl = coverPhotoUrl,
    isJoined = isJoined,
    isBookmarked = isBookmarked
)
