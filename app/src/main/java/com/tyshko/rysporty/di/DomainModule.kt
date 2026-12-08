package com.tyshko.rysporty.di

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
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val domainModule = module {
    single { RegistrationValidator() }
    single { ProfileValidator() }
    single { EventValidator(profileValidator = get()) }

    // Auth
    factoryOf(::RegisterUseCase)
    factoryOf(::LoginUseCase)
    factoryOf(::LogoutUseCase)
    factoryOf(::ObserveAuthStateUseCase)

    // User
    factoryOf(::GetMyProfileUseCase)
    factoryOf(::ObserveMyProfileUseCase)
    factoryOf(::GetUserProfileUseCase)
    factoryOf(::UpdateProfileUseCase)
    factoryOf(::UploadAvatarUseCase)
    factoryOf(::DeleteAvatarUseCase)
    factoryOf(::SearchUsersUseCase)
    factoryOf(::GetUserEventsUseCase)

    // Events
    factoryOf(::ObserveFeedUseCase)
    factoryOf(::ObserveBookmarksUseCase)
    factoryOf(::GetNearbyEventsUseCase)
    factoryOf(::GetEventMapPointsUseCase)
    factoryOf(::GetEventDetailsUseCase)
    factoryOf(::CreateEventUseCase)
    factoryOf(::UpdateEventUseCase)
    factoryOf(::CancelEventUseCase)
    factoryOf(::JoinEventUseCase)
    factoryOf(::LeaveEventUseCase)
    factoryOf(::ToggleBookmarkUseCase)
    factoryOf(::GetBookmarksUseCase)
    factoryOf(::AddEventPhotosUseCase)
    factoryOf(::DeleteEventPhotoUseCase)
    factoryOf(::ReportEventUseCase)
    factoryOf(::AddEventToCalendarUseCase)

    // Comments, friends, reviews, location
    factoryOf(::GetCommentsUseCase)
    factoryOf(::AddCommentUseCase)
    factoryOf(::DeleteCommentUseCase)
    factoryOf(::GetFriendsUseCase)
    factoryOf(::GetFriendRequestsUseCase)
    factoryOf(::SendFriendRequestUseCase)
    factoryOf(::RespondToFriendRequestUseCase)
    factoryOf(::RemoveFriendUseCase)
    factoryOf(::LeaveReviewUseCase)
    factoryOf(::GetOrganizerReviewsUseCase)
    factoryOf(::GetCurrentLocationUseCase)
}
