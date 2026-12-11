package com.tyshko.rysporty.testing

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.common.Page
import com.tyshko.domain.model.auth.AuthSession
import com.tyshko.domain.model.auth.Credentials
import com.tyshko.domain.model.auth.RegistrationData
import com.tyshko.domain.model.comment.Comment
import com.tyshko.domain.model.common.GeoPoint
import com.tyshko.domain.model.common.ImageFile
import com.tyshko.domain.model.enums.EventStatus
import com.tyshko.domain.model.enums.FriendRequestDirection
import com.tyshko.domain.model.enums.RelationStatus
import com.tyshko.domain.model.enums.UserEventsType
import com.tyshko.domain.model.event.CalendarEntry
import com.tyshko.domain.model.event.EventCard
import com.tyshko.domain.model.event.EventDetails
import com.tyshko.domain.model.event.EventDraft
import com.tyshko.domain.model.event.EventFilter
import com.tyshko.domain.model.event.EventMapPoint
import com.tyshko.domain.model.event.EventPhoto
import com.tyshko.domain.model.event.EventReport
import com.tyshko.domain.model.event.Participation
import com.tyshko.domain.model.friend.FriendRequest
import com.tyshko.domain.model.friend.FriendRequests
import com.tyshko.domain.model.friend.FriendshipState
import com.tyshko.domain.model.review.OrganizerReviews
import com.tyshko.domain.model.review.Review
import com.tyshko.domain.model.review.ReviewDraft
import com.tyshko.domain.model.user.ProfileUpdate
import com.tyshko.domain.model.user.UserProfile
import com.tyshko.domain.model.user.UserShort
import com.tyshko.domain.repository.AuthRepository
import com.tyshko.domain.repository.CalendarRepository
import com.tyshko.domain.repository.CommentRepository
import com.tyshko.domain.repository.EventRepository
import com.tyshko.domain.repository.FriendRepository
import com.tyshko.domain.repository.LocationRepository
import com.tyshko.domain.repository.ReviewRepository
import com.tyshko.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.Instant

/** When [failure] is set, every call of the fake returns it. */
private fun <T> result(failure: DomainError?, value: () -> T): AppResult<T> =
    failure?.let { AppResult.Failure(it) } ?: AppResult.Success(value())

class FakeAuthRepository(initialSession: AuthSession? = null) : AuthRepository {
    val session = MutableStateFlow(initialSession)
    var failure: DomainError? = null
    var lastCredentials: Credentials? = null
    var lastRegistration: RegistrationData? = null

    override suspend fun register(data: RegistrationData) = result(failure) {
        lastRegistration = data
        AuthSession(1).also { session.value = it }
    }

    override suspend fun login(credentials: Credentials) = result(failure) {
        lastCredentials = credentials
        AuthSession(1).also { session.value = it }
    }

    override suspend fun logout(): AppResult<Unit> {
        session.value = null
        return AppResult.Success(Unit)
    }

    override fun observeSession(): Flow<AuthSession?> = session
}

class FakeLocationRepository(var location: GeoPoint? = TestData.KYIV) : LocationRepository {
    override suspend fun getCurrentLocation(): AppResult<GeoPoint> =
        location?.let { AppResult.Success(it) } ?: AppResult.Failure(DomainError.LocationUnavailable)
}

class FakeCalendarRepository : CalendarRepository {
    val entries = mutableListOf<CalendarEntry>()
    override suspend fun addToCalendar(entry: CalendarEntry): AppResult<Unit> {
        entries += entry
        return AppResult.Success(Unit)
    }
}

class FakeEventRepository : EventRepository {
    val feed = MutableStateFlow<List<EventCard>>(emptyList())
    val bookmarks = MutableStateFlow<List<EventCard>>(emptyList())
    val details = mutableMapOf<Long, EventDetails>()
    var remoteEvents: List<EventCard> = emptyList()
    var mapPoints: List<EventMapPoint> = emptyList()
    var userEvents: Map<UserEventsType, List<EventCard>> = emptyMap()
    var pageSize = 20
    var failure: DomainError? = null

    val requestedFilters = mutableListOf<EventFilter>()
    val requestedPages = mutableListOf<Int>()
    val createdDrafts = mutableListOf<EventDraft>()
    val updatedDrafts = mutableListOf<Pair<Long, EventDraft>>()
    val uploadedPhotos = mutableListOf<List<ImageFile>>()
    val reports = mutableListOf<Pair<Long, EventReport>>()
    var joinCalls = 0
    var cancelCalls = 0

    override fun observeFeed(): Flow<List<EventCard>> = feed
    override fun observeBookmarks(): Flow<List<EventCard>> = bookmarks

    override suspend fun getEvents(filter: EventFilter, page: Int, pageSize: Int) = result(failure) {
        requestedFilters += filter
        requestedPages += page
        val items = remoteEvents.drop(page * pageSize).take(pageSize)
        feed.value = if (page == 0) items else feed.value + items
        Page(items, page, pageSize, remoteEvents.size.toLong(), (page + 1) * pageSize < remoteEvents.size)
    }

    override suspend fun getMapPoints(filter: EventFilter) = result(failure) {
        requestedFilters += filter
        mapPoints
    }

    override suspend fun getEventDetails(eventId: Long, userLocation: GeoPoint?): AppResult<EventDetails> {
        failure?.let { return AppResult.Failure(it) }
        return details[eventId]?.let { AppResult.Success(it) } ?: AppResult.Failure(DomainError.NotFound())
    }

    override suspend fun createEvent(draft: EventDraft) = result(failure) {
        createdDrafts += draft
        TestData.details(id = 100, title = draft.title, isCreator = true, isJoined = true, participantsCount = 1)
            .also { details[it.id] = it }
    }

    override suspend fun updateEvent(eventId: Long, draft: EventDraft) = result(failure) {
        updatedDrafts += eventId to draft
        details.getValue(eventId).copy(title = draft.title).also { details[eventId] = it }
    }

    override suspend fun cancelEvent(eventId: Long) = result(failure) {
        cancelCalls++
        details[eventId]?.let { details[eventId] = it.copy(status = EventStatus.CANCELLED) }
        Unit
    }

    override suspend fun joinEvent(eventId: Long) = result(failure) {
        joinCalls++
        val event = details.getValue(eventId)
        val updated = event.copy(isJoined = true, participantsCount = event.participantsCount + 1)
        details[eventId] = updated
        feed.value = feed.value.map { if (it.id == eventId) it.copy(isJoined = true) else it }
        Participation(eventId, true, updated.participantsCount, updated.status)
    }

    override suspend fun leaveEvent(eventId: Long) = result(failure) {
        val event = details.getValue(eventId)
        val updated = event.copy(isJoined = false, participantsCount = event.participantsCount - 1)
        details[eventId] = updated
        Participation(eventId, false, updated.participantsCount, updated.status)
    }

    override suspend fun setBookmark(eventId: Long, bookmarked: Boolean) = result(failure) {
        feed.value = feed.value.map { if (it.id == eventId) it.copy(isBookmarked = bookmarked) else it }
        bookmarks.value = feed.value.filter { it.isBookmarked }
        details[eventId]?.let { details[eventId] = it.copy(isBookmarked = bookmarked) }
        bookmarked
    }

    override suspend fun getBookmarks() = result(failure) { bookmarks.value }

    override suspend fun getUserEvents(userId: Long, type: UserEventsType) = result(failure) {
        userEvents[type].orEmpty()
    }

    override suspend fun addPhotos(eventId: Long, photos: List<ImageFile>) = result(failure) {
        uploadedPhotos += photos
        photos.mapIndexed { index, _ -> EventPhoto(index.toLong(), "/uploads/$index.png", index) }
    }

    override suspend fun deletePhoto(eventId: Long, photoId: Long) = result(failure) { Unit }

    override suspend fun reportEvent(eventId: Long, report: EventReport) = result(failure) {
        reports += eventId to report
        Unit
    }
}

class FakeUserRepository(initialProfile: UserProfile = TestData.profile()) : UserRepository {
    private val myProfile = MutableStateFlow<UserProfile?>(null)
    var remoteProfile: UserProfile = initialProfile
    val otherProfiles = mutableMapOf<Long, UserProfile>()
    var searchResults: List<UserShort> = emptyList()
    var failure: DomainError? = null
    var lastUpdate: ProfileUpdate? = null
    val searchQueries = mutableListOf<String>()

    override fun observeMyProfile(): Flow<UserProfile?> = myProfile

    override suspend fun getMyProfile() = result(failure) { remoteProfile.also { myProfile.value = it } }

    override suspend fun getProfile(userId: Long): AppResult<UserProfile> {
        failure?.let { return AppResult.Failure(it) }
        return otherProfiles[userId]?.let { AppResult.Success(it) } ?: AppResult.Failure(DomainError.NotFound())
    }

    override suspend fun updateProfile(update: ProfileUpdate) = result(failure) {
        lastUpdate = update
        remoteProfile = remoteProfile.copy(
            firstName = update.firstName,
            lastName = update.lastName,
            nickname = update.nickname,
            phone = update.phone,
            birthDate = update.birthDate
        )
        remoteProfile.also { myProfile.value = it }
    }

    override suspend fun uploadAvatar(image: ImageFile) = result(failure) {
        remoteProfile = remoteProfile.copy(avatarUrl = "http://test/uploads/avatar.png")
        remoteProfile
    }

    override suspend fun deleteAvatar() = result(failure) {
        remoteProfile = remoteProfile.copy(avatarUrl = null)
        remoteProfile
    }

    override suspend fun searchUsers(query: String) = result(failure) {
        searchQueries += query
        searchResults
    }
}

class FakeCommentRepository : CommentRepository {
    val comments = mutableListOf<Comment>()
    var failure: DomainError? = null
    var pageSize = 20

    override suspend fun getComments(eventId: Long, page: Int, pageSize: Int) = result(failure) {
        val items = comments.drop(page * pageSize).take(pageSize)
        Page(items, page, pageSize, comments.size.toLong(), (page + 1) * pageSize < comments.size)
    }

    override suspend fun addComment(eventId: Long, content: String) = result(failure) {
        TestData.comment(id = (comments.maxOfOrNull { it.id } ?: 0) + 1, content = content, author = TestData.user())
            .also { comments.add(0, it) }
    }

    override suspend fun deleteComment(eventId: Long, commentId: Long) = result(failure) {
        comments.removeAll { it.id == commentId }
        Unit
    }
}

class FakeFriendRepository : FriendRepository {
    val friends = mutableListOf<UserShort>()
    val incoming = mutableListOf<FriendRequest>()
    val outgoing = mutableListOf<FriendRequest>()
    var failure: DomainError? = null

    fun addIncoming(id: Long, user: UserShort) {
        incoming += FriendRequest(id, user, FriendRequestDirection.INCOMING, Instant.parse("2026-12-05T10:00:00Z"))
    }

    override suspend fun getFriends() = result(failure) { friends.toList() }

    override suspend fun getFriendRequests() = result(failure) { FriendRequests(incoming.toList(), outgoing.toList()) }

    override suspend fun sendFriendRequest(userId: Long) = result(failure) {
        FriendshipState(userId, RelationStatus.REQUEST_SENT, 50)
    }

    override suspend fun respondToFriendRequest(requestId: Long, accept: Boolean) = result(failure) {
        val request = incoming.first { it.id == requestId }
        incoming.remove(request)
        if (accept) friends += request.user
        FriendshipState(request.user.id, if (accept) RelationStatus.FRIENDS else RelationStatus.NONE, requestId.takeIf { accept })
    }

    override suspend fun removeFriend(userId: Long) = result(failure) {
        friends.removeAll { it.id == userId }
        outgoing.removeAll { it.user.id == userId }
        FriendshipState(userId, RelationStatus.NONE, null)
    }
}

class FakeReviewRepository : ReviewRepository {
    val drafts = mutableListOf<Pair<Long, ReviewDraft>>()
    var failure: DomainError? = null

    override suspend fun leaveReview(eventId: Long, draft: ReviewDraft) = result(failure) {
        drafts += eventId to draft
        Review(1, eventId, null, draft.rating, draft.comment, Instant.now(), TestData.user())
    }

    override suspend fun getOrganizerReviews(userId: Long) = result(failure) {
        OrganizerReviews(averageRating = 4.5, count = 1, items = listOf(Review(1, 1, "Пробіжка", 5, "Супер", Instant.now(), TestData.user(id = 2))))
    }
}
