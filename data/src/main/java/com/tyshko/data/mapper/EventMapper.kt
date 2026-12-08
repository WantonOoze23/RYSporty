package com.tyshko.data.mapper

import com.tyshko.data.remote.ImageUrlResolver
import com.tyshko.data.remote.dto.EventCardDto
import com.tyshko.data.remote.dto.EventDetailsDto
import com.tyshko.data.remote.dto.EventMapPointDto
import com.tyshko.data.remote.dto.EventPhotoDto
import com.tyshko.data.remote.dto.EventRequest
import com.tyshko.data.remote.dto.ParticipationResponse
import com.tyshko.data.remote.dto.ReportRequest
import com.tyshko.data.remote.dto.WeatherDto
import com.tyshko.domain.model.common.GeoPoint
import com.tyshko.domain.model.event.EventCard
import com.tyshko.domain.model.event.EventDetails
import com.tyshko.domain.model.event.EventDraft
import com.tyshko.domain.model.event.EventFilter
import com.tyshko.domain.model.event.EventMapPoint
import com.tyshko.domain.model.event.EventPhoto
import com.tyshko.domain.model.event.EventReport
import com.tyshko.domain.model.event.Participation
import com.tyshko.domain.model.event.Weather

internal fun EventCardDto.toDomain(urls: ImageUrlResolver) = EventCard(
    id = id,
    title = title,
    shortDescription = shortDescription,
    sportType = sportType,
    environment = environment,
    difficulty = difficulty,
    startTime = startTime.toInstant(),
    durationMinutes = durationMinutes,
    address = address,
    status = status,
    participantsCount = participantsCount,
    maxParticipants = maxParticipants,
    distanceKm = distanceKm,
    coverPhotoUrl = urls.resolve(coverPhotoUrl),
    isJoined = isJoined,
    isBookmarked = isBookmarked
)

internal fun EventPhotoDto.toDomain(urls: ImageUrlResolver) = EventPhoto(
    id = id,
    imageUrl = urls.resolve(imageUrl) ?: imageUrl,
    sortOrder = sortOrder
)

internal fun WeatherDto.toDomain() = Weather(
    temperature = temperature,
    weatherCode = weatherCode,
    updatedAt = updatedAt.toInstant()
)

internal fun EventDetailsDto.toDomain(urls: ImageUrlResolver) = EventDetails(
    id = id,
    title = title,
    description = description,
    sportType = sportType,
    environment = environment,
    difficulty = difficulty,
    startTime = startTime.toInstant(),
    durationMinutes = durationMinutes,
    location = GeoPoint(latitude, longitude),
    address = address,
    minAge = minAge,
    maxAge = maxAge,
    maxParticipants = maxParticipants,
    status = status,
    participantsCount = participantsCount,
    photos = photos.map { it.toDomain(urls) },
    weather = weather?.toDomain(),
    creator = creator.toDomain(urls),
    participants = participants.map { it.toDomain(urls) },
    commentsCount = commentsCount,
    distanceKm = distanceKm,
    isJoined = isJoined,
    isBookmarked = isBookmarked,
    isCreator = isCreator,
    canReview = canReview,
    createdAt = createdAt.toInstant()
)

internal fun EventMapPointDto.toDomain() = EventMapPoint(
    id = id,
    title = title,
    sportType = sportType,
    status = status,
    location = GeoPoint(latitude, longitude),
    startTime = startTime.toInstant()
)

internal fun ParticipationResponse.toDomain() = Participation(
    eventId = eventId,
    isJoined = isJoined,
    participantsCount = participantsCount,
    status = status
)

internal fun EventDraft.toRequest() = EventRequest(
    title = title,
    description = description,
    sportType = sportType,
    environment = environment,
    difficulty = difficulty,
    startTime = startTime.toString(),
    durationMinutes = durationMinutes,
    latitude = location.latitude,
    longitude = location.longitude,
    address = address,
    minAge = minAge,
    maxAge = maxAge,
    maxParticipants = maxParticipants
)

internal fun EventReport.toRequest() = ReportRequest(reason = reason, details = details)

/** Query parameters for GET /events and GET /events/map; absent filters are omitted. */
internal fun EventFilter.toQueryMap(): Map<String, String> = buildMap {
    location?.let {
        put("lat", it.latitude.toString())
        put("lng", it.longitude.toString())
    }
    put("radiusKm", radiusKm.toString())
    if (sportTypes.isNotEmpty()) put("sportType", sportTypes.joinToString(",") { it.name })
    difficulty?.let { put("difficulty", it.name) }
    environment?.let { put("environment", it.name) }
    dateFrom?.let { put("dateFrom", it.toString()) }
    dateTo?.let { put("dateTo", it.toString()) }
    search?.takeIf { it.isNotBlank() }?.let { put("search", it) }
    put("sort", sort.name.lowercase())
}
