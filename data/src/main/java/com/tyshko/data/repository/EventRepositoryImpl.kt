package com.tyshko.data.repository

import com.tyshko.data.local.dao.EventDao
import com.tyshko.data.local.entity.EventDetailsEntity
import com.tyshko.data.mapper.toDomain
import com.tyshko.data.mapper.toEntity
import com.tyshko.data.mapper.toPage
import com.tyshko.data.mapper.toQueryMap
import com.tyshko.data.mapper.toRequest
import com.tyshko.data.remote.ImageUrlResolver
import com.tyshko.data.remote.MultipartFactory
import com.tyshko.data.remote.api.EventApi
import com.tyshko.data.remote.dto.EventDetailsDto
import com.tyshko.data.remote.safeApiCall
import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.Page
import com.tyshko.domain.model.common.GeoPoint
import com.tyshko.domain.model.common.ImageFile
import com.tyshko.domain.model.enums.EventStatus
import com.tyshko.domain.model.enums.UserEventsType
import com.tyshko.domain.model.event.EventCard
import com.tyshko.domain.model.event.EventDetails
import com.tyshko.domain.model.event.EventDraft
import com.tyshko.domain.model.event.EventFilter
import com.tyshko.domain.model.event.EventMapPoint
import com.tyshko.domain.model.event.EventPhoto
import com.tyshko.domain.model.event.EventReport
import com.tyshko.domain.model.event.Participation
import com.tyshko.domain.repository.EventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import java.time.Instant

class EventRepositoryImpl(
    private val eventApi: EventApi,
    private val eventDao: EventDao,
    private val urls: ImageUrlResolver,
    private val json: Json
) : EventRepository {

    override fun observeFeed(): Flow<List<EventCard>> =
        eventDao.observeFeed().map { cards -> cards.map { it.toDomain() } }

    override fun observeBookmarks(): Flow<List<EventCard>> =
        eventDao.observeBookmarks().map { cards -> cards.map { it.toDomain() } }

    override suspend fun getEvents(filter: EventFilter, page: Int, pageSize: Int): AppResult<Page<EventCard>> {
        val result = safeApiCall {
            eventApi.getEvents(filter.toQueryMap(), page, pageSize).toPage { it.toDomain(urls) }
        }
        if (result is AppResult.Success) {
            eventDao.saveFeedPage(
                cards = result.data.items.map { it.toEntity() },
                firstPosition = page * pageSize,
                replace = page == 0
            )
        }
        return result
    }

    override suspend fun getMapPoints(filter: EventFilter): AppResult<List<EventMapPoint>> =
        safeApiCall { eventApi.getMapPoints(filter.toQueryMap()).map { it.toDomain() } }

    override suspend fun getEventDetails(eventId: Long, userLocation: GeoPoint?): AppResult<EventDetails> =
        loadDetails { eventApi.getEvent(eventId, userLocation?.latitude, userLocation?.longitude) }
            .orCached { readCachedDetails(eventId)?.toDomain(urls) }

    override suspend fun createEvent(draft: EventDraft): AppResult<EventDetails> =
        loadDetails { eventApi.createEvent(draft.toRequest()) }

    override suspend fun updateEvent(eventId: Long, draft: EventDraft): AppResult<EventDetails> =
        loadDetails { eventApi.updateEvent(eventId, draft.toRequest()) }

    override suspend fun cancelEvent(eventId: Long): AppResult<Unit> =
        safeApiCall {
            eventApi.cancelEvent(eventId)
            eventDao.updateStatus(eventId, EventStatus.CANCELLED.name)
            updateCachedDetails(eventId) { it.copy(status = EventStatus.CANCELLED) }
        }

    override suspend fun joinEvent(eventId: Long): AppResult<Participation> =
        safeApiCall { eventApi.join(eventId).toDomain().also { saveParticipation(it) } }

    override suspend fun leaveEvent(eventId: Long): AppResult<Participation> =
        safeApiCall { eventApi.leave(eventId).toDomain().also { saveParticipation(it) } }

    override suspend fun setBookmark(eventId: Long, bookmarked: Boolean): AppResult<Boolean> =
        safeApiCall {
            val response = if (bookmarked) eventApi.addBookmark(eventId) else eventApi.removeBookmark(eventId)
            eventDao.updateBookmark(eventId, response.isBookmarked)
            updateCachedDetails(eventId) { it.copy(isBookmarked = response.isBookmarked) }
            response.isBookmarked
        }

    override suspend fun getBookmarks(): AppResult<List<EventCard>> =
        safeApiCall {
            eventApi.getBookmarks().map { it.toDomain(urls) }
                .also { cards -> eventDao.replaceBookmarks(cards.map { it.toEntity() }) }
        }

    override suspend fun getUserEvents(userId: Long, type: UserEventsType): AppResult<List<EventCard>> =
        safeApiCall { eventApi.getUserEvents(userId, type.name).map { it.toDomain(urls) } }

    override suspend fun addPhotos(eventId: Long, photos: List<ImageFile>): AppResult<List<EventPhoto>> =
        safeApiCall {
            val uploaded = eventApi.uploadPhotos(eventId, MultipartFactory.imageParts(photos))
            updateCachedDetails(eventId) { it.copy(photos = uploaded) }
            uploaded.map { it.toDomain(urls) }
        }

    override suspend fun deletePhoto(eventId: Long, photoId: Long): AppResult<Unit> =
        safeApiCall {
            eventApi.deletePhoto(eventId, photoId)
            updateCachedDetails(eventId) { dto -> dto.copy(photos = dto.photos.filterNot { it.id == photoId }) }
        }

    override suspend fun reportEvent(eventId: Long, report: EventReport): AppResult<Unit> =
        safeApiCall {
            eventApi.report(eventId, report.toRequest())
            Unit
        }

    private suspend fun loadDetails(call: suspend () -> EventDetailsDto): AppResult<EventDetails> =
        safeApiCall {
            val dto = call()
            saveDetails(dto)
            dto.toDomain(urls)
        }

    private suspend fun saveParticipation(participation: Participation) {
        eventDao.updateParticipation(
            eventId = participation.eventId,
            isJoined = participation.isJoined,
            participantsCount = participation.participantsCount,
            status = participation.status.name
        )
        updateCachedDetails(participation.eventId) {
            it.copy(
                isJoined = participation.isJoined,
                participantsCount = participation.participantsCount,
                status = participation.status
            )
        }
    }

    private suspend fun saveDetails(dto: EventDetailsDto) {
        eventDao.upsertDetails(
            EventDetailsEntity(
                id = dto.id,
                payload = json.encodeToString(EventDetailsDto.serializer(), dto),
                cachedAt = Instant.now()
            )
        )
    }

    private suspend fun readCachedDetails(eventId: Long): EventDetailsDto? =
        eventDao.getDetails(eventId)?.let { entity ->
            runCatching { json.decodeFromString(EventDetailsDto.serializer(), entity.payload) }.getOrNull()
        }

    private suspend fun updateCachedDetails(eventId: Long, transform: (EventDetailsDto) -> EventDetailsDto) {
        readCachedDetails(eventId)?.let { saveDetails(transform(it)) }
    }
}
