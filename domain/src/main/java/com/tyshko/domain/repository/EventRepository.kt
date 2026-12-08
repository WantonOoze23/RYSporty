package com.tyshko.domain.repository

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.Page
import com.tyshko.domain.model.common.GeoPoint
import com.tyshko.domain.model.common.ImageFile
import com.tyshko.domain.model.enums.UserEventsType
import com.tyshko.domain.model.event.EventCard
import com.tyshko.domain.model.event.EventDetails
import com.tyshko.domain.model.event.EventDraft
import com.tyshko.domain.model.event.EventFilter
import com.tyshko.domain.model.event.EventMapPoint
import com.tyshko.domain.model.event.EventPhoto
import com.tyshko.domain.model.event.EventReport
import com.tyshko.domain.model.event.Participation
import kotlinx.coroutines.flow.Flow

interface EventRepository {
    /** Cached feed (all pages loaded by the last getEvents calls); emits immediately, even offline. */
    fun observeFeed(): Flow<List<EventCard>>

    /** Cached bookmarks, updated by getBookmarks and setBookmark. */
    fun observeBookmarks(): Flow<List<EventCard>>

    suspend fun getEvents(filter: EventFilter, page: Int, pageSize: Int): AppResult<Page<EventCard>>
    suspend fun getMapPoints(filter: EventFilter): AppResult<List<EventMapPoint>>

    /** [userLocation] lets the server compute the distance to the start point. */
    suspend fun getEventDetails(eventId: Long, userLocation: GeoPoint?): AppResult<EventDetails>

    suspend fun createEvent(draft: EventDraft): AppResult<EventDetails>
    suspend fun updateEvent(eventId: Long, draft: EventDraft): AppResult<EventDetails>

    /** Sets status CANCELLED; the event is not deleted. */
    suspend fun cancelEvent(eventId: Long): AppResult<Unit>

    suspend fun joinEvent(eventId: Long): AppResult<Participation>
    suspend fun leaveEvent(eventId: Long): AppResult<Participation>

    /** Returns the new bookmark state. */
    suspend fun setBookmark(eventId: Long, bookmarked: Boolean): AppResult<Boolean>
    suspend fun getBookmarks(): AppResult<List<EventCard>>

    suspend fun getUserEvents(userId: Long, type: UserEventsType): AppResult<List<EventCard>>

    /** Returns all photos of the event after upload. */
    suspend fun addPhotos(eventId: Long, photos: List<ImageFile>): AppResult<List<EventPhoto>>
    suspend fun deletePhoto(eventId: Long, photoId: Long): AppResult<Unit>

    suspend fun reportEvent(eventId: Long, report: EventReport): AppResult<Unit>
}
