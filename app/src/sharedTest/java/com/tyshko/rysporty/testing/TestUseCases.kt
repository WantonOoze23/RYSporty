package com.tyshko.rysporty.testing

import com.tyshko.domain.usecase.auth.LoginUseCase
import com.tyshko.domain.usecase.auth.LogoutUseCase
import com.tyshko.domain.usecase.auth.ObserveAuthStateUseCase
import com.tyshko.domain.usecase.auth.RegisterUseCase
import com.tyshko.domain.usecase.comment.AddCommentUseCase
import com.tyshko.domain.usecase.comment.DeleteCommentUseCase
import com.tyshko.domain.usecase.comment.GetCommentsUseCase
import com.tyshko.domain.usecase.event.AddEventPhotosUseCase
import com.tyshko.domain.usecase.event.AddEventToCalendarUseCase
import com.tyshko.domain.usecase.event.CancelEventUseCase
import com.tyshko.domain.usecase.event.CreateEventUseCase
import com.tyshko.domain.usecase.event.DeleteEventPhotoUseCase
import com.tyshko.domain.usecase.event.GetBookmarksUseCase
import com.tyshko.domain.usecase.event.GetEventDetailsUseCase
import com.tyshko.domain.usecase.event.GetEventMapPointsUseCase
import com.tyshko.domain.usecase.event.GetNearbyEventsUseCase
import com.tyshko.domain.usecase.event.JoinEventUseCase
import com.tyshko.domain.usecase.event.LeaveEventUseCase
import com.tyshko.domain.usecase.event.ObserveBookmarksUseCase
import com.tyshko.domain.usecase.event.ObserveFeedUseCase
import com.tyshko.domain.usecase.event.ReportEventUseCase
import com.tyshko.domain.usecase.event.ToggleBookmarkUseCase
import com.tyshko.domain.usecase.event.UpdateEventUseCase
import com.tyshko.domain.usecase.friend.GetFriendRequestsUseCase
import com.tyshko.domain.usecase.friend.GetFriendsUseCase
import com.tyshko.domain.usecase.friend.RemoveFriendUseCase
import com.tyshko.domain.usecase.friend.RespondToFriendRequestUseCase
import com.tyshko.domain.usecase.friend.SendFriendRequestUseCase
import com.tyshko.domain.usecase.location.GetCurrentLocationUseCase
import com.tyshko.domain.usecase.review.GetOrganizerReviewsUseCase
import com.tyshko.domain.usecase.review.LeaveReviewUseCase
import com.tyshko.domain.usecase.user.DeleteAvatarUseCase
import com.tyshko.domain.usecase.user.GetMyProfileUseCase
import com.tyshko.domain.usecase.user.GetUserEventsUseCase
import com.tyshko.domain.usecase.user.GetUserProfileUseCase
import com.tyshko.domain.usecase.user.ObserveMyProfileUseCase
import com.tyshko.domain.usecase.user.SearchUsersUseCase
import com.tyshko.domain.usecase.user.UpdateProfileUseCase
import com.tyshko.domain.usecase.user.UploadAvatarUseCase
import com.tyshko.domain.validation.EventValidator
import com.tyshko.domain.validation.ProfileValidator
import com.tyshko.domain.validation.RegistrationValidator

/**
 * Real use cases wired to fake repositories, so ViewModel tests exercise
 * the actual domain logic (validation, location fallback) without a server.
 */
class TestUseCases(
    val auth: FakeAuthRepository = FakeAuthRepository(),
    val events: FakeEventRepository = FakeEventRepository(),
    val users: FakeUserRepository = FakeUserRepository(),
    val comments: FakeCommentRepository = FakeCommentRepository(),
    val friends: FakeFriendRepository = FakeFriendRepository(),
    val reviews: FakeReviewRepository = FakeReviewRepository(),
    val location: FakeLocationRepository = FakeLocationRepository(),
    val calendar: FakeCalendarRepository = FakeCalendarRepository()
) {
    private val registrationValidator = RegistrationValidator()
    private val profileValidator = ProfileValidator()
    private val eventValidator = EventValidator()

    val login get() = LoginUseCase(auth, registrationValidator)
    val register get() = RegisterUseCase(auth, registrationValidator)
    val logout get() = LogoutUseCase(auth)
    val observeAuthState get() = ObserveAuthStateUseCase(auth)

    val observeFeed get() = ObserveFeedUseCase(events)
    val observeBookmarks get() = ObserveBookmarksUseCase(events)
    val getNearbyEvents get() = GetNearbyEventsUseCase(events, location)
    val getMapPoints get() = GetEventMapPointsUseCase(events, location)
    val getEventDetails get() = GetEventDetailsUseCase(events, location)
    val createEvent get() = CreateEventUseCase(events, eventValidator)
    val updateEvent get() = UpdateEventUseCase(events, eventValidator)
    val cancelEvent get() = CancelEventUseCase(events)
    val joinEvent get() = JoinEventUseCase(events)
    val leaveEvent get() = LeaveEventUseCase(events)
    val toggleBookmark get() = ToggleBookmarkUseCase(events)
    val getBookmarks get() = GetBookmarksUseCase(events)
    val addEventPhotos get() = AddEventPhotosUseCase(events, eventValidator)
    val deleteEventPhoto get() = DeleteEventPhotoUseCase(events)
    val reportEvent get() = ReportEventUseCase(events, eventValidator)
    val addToCalendar get() = AddEventToCalendarUseCase(calendar)
    val getUserEvents get() = GetUserEventsUseCase(events)

    val getMyProfile get() = GetMyProfileUseCase(users)
    val observeMyProfile get() = ObserveMyProfileUseCase(users)
    val getUserProfile get() = GetUserProfileUseCase(users)
    val updateProfile get() = UpdateProfileUseCase(users, profileValidator)
    val uploadAvatar get() = UploadAvatarUseCase(users, profileValidator)
    val deleteAvatar get() = DeleteAvatarUseCase(users)
    val searchUsers get() = SearchUsersUseCase(users)

    val getComments get() = GetCommentsUseCase(comments)
    val addComment get() = AddCommentUseCase(comments, eventValidator)
    val deleteComment get() = DeleteCommentUseCase(comments)

    val getFriends get() = GetFriendsUseCase(friends)
    val getFriendRequests get() = GetFriendRequestsUseCase(friends)
    val sendFriendRequest get() = SendFriendRequestUseCase(friends)
    val respondToFriendRequest get() = RespondToFriendRequestUseCase(friends)
    val removeFriend get() = RemoveFriendUseCase(friends)

    val leaveReview get() = LeaveReviewUseCase(reviews, eventValidator)
    val getOrganizerReviews get() = GetOrganizerReviewsUseCase(reviews)
    val getCurrentLocation get() = GetCurrentLocationUseCase(location)
}
