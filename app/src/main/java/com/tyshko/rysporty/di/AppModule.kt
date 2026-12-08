package com.tyshko.rysporty.di

import com.tyshko.rysporty.feature.auth.login.LoginViewModel
import com.tyshko.rysporty.feature.auth.register.RegisterViewModel
import com.tyshko.rysporty.feature.bookmarks.BookmarksViewModel
import com.tyshko.rysporty.feature.event.comments.CommentsViewModel
import com.tyshko.rysporty.feature.event.details.EventDetailsViewModel
import com.tyshko.rysporty.feature.event.editor.EventEditorViewModel
import com.tyshko.rysporty.feature.feed.FeedViewModel
import com.tyshko.rysporty.feature.friends.FriendsViewModel
import com.tyshko.rysporty.feature.landing.LandingViewModel
import com.tyshko.rysporty.feature.map.MapViewModel
import com.tyshko.rysporty.feature.profile.edit.EditProfileViewModel
import com.tyshko.rysporty.feature.profile.reviews.ReviewsViewModel
import com.tyshko.rysporty.feature.profile.view.ProfileViewModel
import com.tyshko.rysporty.navigation.SessionViewModel
import com.tyshko.rysporty.util.AddressResolver
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single { AddressResolver(androidContext()) }

    viewModelOf(::SessionViewModel)
    viewModelOf(::LandingViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::RegisterViewModel)
    viewModelOf(::FeedViewModel)
    viewModelOf(::MapViewModel)
    viewModelOf(::EventDetailsViewModel)
    viewModelOf(::EventEditorViewModel)
    viewModelOf(::CommentsViewModel)
    viewModelOf(::BookmarksViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::EditProfileViewModel)
    viewModelOf(::ReviewsViewModel)
    viewModelOf(::FriendsViewModel)
}
