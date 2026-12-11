package com.tyshko.rysporty.testing

import androidx.lifecycle.SavedStateHandle
import com.tyshko.rysporty.feature.auth.login.LoginViewModel
import com.tyshko.rysporty.feature.auth.register.RegisterViewModel
import com.tyshko.rysporty.feature.bookmarks.BookmarksViewModel
import com.tyshko.rysporty.feature.event.comments.CommentsViewModel
import com.tyshko.rysporty.feature.event.details.EventDetailsViewModel
import com.tyshko.rysporty.feature.feed.FeedViewModel
import com.tyshko.rysporty.feature.friends.FriendsViewModel
import com.tyshko.rysporty.feature.landing.LandingViewModel
import com.tyshko.rysporty.feature.map.MapViewModel
import com.tyshko.rysporty.feature.profile.view.ProfileViewModel

/** ViewModel factories shared by unit and UI tests. */
fun TestUseCases.landingViewModel() = LandingViewModel(observeAuthState)

fun TestUseCases.loginViewModel() = LoginViewModel(login)

fun TestUseCases.registerViewModel() = RegisterViewModel(register)

fun TestUseCases.feedViewModel() = FeedViewModel(observeFeed, getNearbyEvents, toggleBookmark, joinEvent)

fun TestUseCases.mapViewModel() = MapViewModel(getMapPoints, getCurrentLocation)

fun TestUseCases.bookmarksViewModel() = BookmarksViewModel(observeBookmarks, getBookmarks, toggleBookmark, joinEvent)

fun TestUseCases.eventDetailsViewModel(eventId: Long) = EventDetailsViewModel(
    savedStateHandle = SavedStateHandle(mapOf("eventId" to eventId)),
    getEventDetails = getEventDetails,
    joinEvent = joinEvent,
    leaveEvent = leaveEvent,
    toggleBookmarkUseCase = toggleBookmark,
    cancelEvent = cancelEvent,
    reportEvent = reportEvent,
    leaveReview = leaveReview,
    addToCalendarUseCase = addToCalendar
)

fun TestUseCases.commentsViewModel(eventId: Long) = CommentsViewModel(
    savedStateHandle = SavedStateHandle(mapOf("eventId" to eventId)),
    getComments = getComments,
    addComment = addComment,
    deleteComment = deleteComment
)

/** [userId] = null opens the own profile, as the profile tab does. */
fun TestUseCases.profileViewModel(userId: Long? = null) = ProfileViewModel(
    savedStateHandle = SavedStateHandle(if (userId != null) mapOf("userId" to userId) else emptyMap()),
    observeMyProfile = observeMyProfile,
    getMyProfile = getMyProfile,
    getUserProfile = getUserProfile,
    getUserEvents = getUserEvents,
    sendFriendRequest = sendFriendRequest,
    respondToFriendRequest = respondToFriendRequest,
    removeFriend = removeFriend,
    logoutUseCase = logout
)

fun TestUseCases.friendsViewModel() = FriendsViewModel(
    getFriends, getFriendRequests, searchUsers, sendFriendRequest, respondToFriendRequest, removeFriend
)
