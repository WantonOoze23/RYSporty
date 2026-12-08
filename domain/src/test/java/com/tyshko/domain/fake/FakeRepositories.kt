package com.tyshko.domain.fake

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.common.Page
import com.tyshko.domain.model.common.GeoPoint
import com.tyshko.domain.model.common.ImageFile
import com.tyshko.domain.model.enums.DifficultyLevel
import com.tyshko.domain.model.enums.EventEnvironment
import com.tyshko.domain.model.enums.EventStatus
import com.tyshko.domain.model.enums.SportType
import com.tyshko.domain.model.enums.UserEventsType
import com.tyshko.domain.model.event.EventCard
import com.tyshko.domain.model.event.EventDetails
import com.tyshko.domain.model.event.EventDraft
import com.tyshko.domain.model.event.EventFilter
import com.tyshko.domain.model.event.EventMapPoint
import com.tyshko.domain.model.event.EventPhoto
import com.tyshko.domain.model.event.EventReport
import com.tyshko.domain.model.event.Participation
import com.tyshko.domain.model.user.UserShort
import com.tyshko.domain.repository.EventRepository
import com.tyshko.domain.repository.LocationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.time.Instant

class FakeLocationRepository(
    var result: AppResult<GeoPoint> = AppResult.Success(GeoPoint(50.4501, 30.5234))
) : LocationRepository {
    override suspend fun getCurrentLocation(): AppResult<GeoPoint> = result
}

/** Records calls; results can be overridden in tests. */
class FakeEventRepository : EventRepository {
    var lastFilter: EventFilter? = null
    var createCalls = 0
    var addPhotosResult: AppResult<List<EventPhoto>> =
        AppResult.Success(listOf(EventPhoto(id = 1, imageUrl = "/uploads/events/1/a.png", sortOrder = 0)))

    override fun observeFeed(): Flow<List<EventCard>> = flowOf(emptyList())
    override fun observeBookmarks(): Flow<List<EventCard>> = flowOf(emptyList())

    override suspend fun getEvents(filter: EventFilter, page: Int, pageSize: Int): AppResult<Page<EventCard>> {
        lastFilter = filter
        return AppResult.Success(Page(emptyList(), page, pageSize, total = 0, hasNext = false))
    }

    override suspend fun getMapPoints(filter: EventFilter): AppResult<List<EventMapPoint>> {
        lastFilter = filter
        return AppResult.Success(emptyList())
    }

    override suspend fun createEvent(draft: EventDraft): AppResult<EventDetails> {
        createCalls++
        return AppResult.Success(sampleDetails(draft))
    }

    override suspend fun addPhotos(eventId: Long, photos: List<ImageFile>): AppResult<List<EventPhoto>> = addPhotosResult

    override suspend fun getEventDetails(eventId: Long, userLocation: GeoPoint?) = notUsed()
    override suspend fun updateEvent(eventId: Long, draft: EventDraft) = notUsed()
    override suspend fun cancelEvent(eventId: Long) = notUsed()
    override suspend fun joinEvent(eventId: Long): AppResult<Participation> = notUsed()
    override suspend fun leaveEvent(eventId: Long): AppResult<Participation> = notUsed()
    override suspend fun setBookmark(eventId: Long, bookmarked: Boolean): AppResult<Boolean> =
        AppResult.Success(bookmarked)
    override suspend fun getBookmarks(): AppResult<List<EventCard>> = notUsed()
    override suspend fun getUserEvents(userId: Long, type: UserEventsType): AppResult<List<EventCard>> = notUsed()
    override suspend fun deletePhoto(eventId: Long, photoId: Long): AppResult<Unit> = notUsed()
    override suspend fun reportEvent(eventId: Long, report: EventReport): AppResult<Unit> = notUsed()

    private fun notUsed(): AppResult<Nothing> = AppResult.Failure(DomainError.Unknown())

    private fun sampleDetails(draft: EventDraft) = EventDetails(
        id = 1,
        title = draft.title,
        description = draft.description,
        sportType = draft.sportType,
        environment = draft.environment,
        difficulty = draft.difficulty,
        startTime = draft.startTime,
        durationMinutes = draft.durationMinutes,
        location = draft.location,
        address = draft.address,
        minAge = draft.minAge,
        maxAge = draft.maxAge,
        maxParticipants = draft.maxParticipants,
        status = EventStatus.ACTIVE,
        participantsCount = 1,
        photos = emptyList(),
        weather = null,
        creator = UserShort(1, "Олена", "Тренерка", "olena", null),
        participants = emptyList(),
        commentsCount = 0,
        distanceKm = null,
        isJoined = true,
        isBookmarked = false,
        isCreator = true,
        canReview = false,
        createdAt = Instant.parse("2026-12-01T10:00:00Z")
    )
}

object TestData {
    val NOW: Instant = Instant.parse("2026-12-01T10:00:00Z")

    fun draft(
        title: String = "Ранкова пробіжка",
        startTime: Instant = NOW.plusSeconds(2 * 24 * 3600),
        minAge: Int? = null,
        maxAge: Int? = null,
        maxParticipants: Int? = 10
    ) = EventDraft(
        title = title,
        description = "5 км легким темпом",
        sportType = SportType.RUNNING,
        environment = EventEnvironment.OUTDOOR,
        difficulty = DifficultyLevel.BEGINNER,
        startTime = startTime,
        durationMinutes = 60,
        location = GeoPoint(50.4547, 30.5238),
        address = "Майдан Незалежності",
        minAge = minAge,
        maxAge = maxAge,
        maxParticipants = maxParticipants
    )

    fun png(sizeBytes: Int = 100) = ImageFile("photo.png", "image/png", ByteArray(sizeBytes))
}
