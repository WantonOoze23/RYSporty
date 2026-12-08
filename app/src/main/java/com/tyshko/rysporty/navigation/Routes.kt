package com.tyshko.rysporty.navigation

import kotlinx.serialization.Serializable

@Serializable data object Landing
@Serializable data object Login
@Serializable data object Register

// Bottom bar tabs
@Serializable data object Feed
@Serializable data object MapTab
@Serializable data object Bookmarks
@Serializable data object MyProfile

@Serializable data class EventDetails(val eventId: Long)

/** [eventId] = [NEW_EVENT] opens the editor in create mode. */
@Serializable data class EventEditor(val eventId: Long = NEW_EVENT) {
    companion object {
        const val NEW_EVENT = -1L
    }
}

@Serializable data class Comments(val eventId: Long)
@Serializable data class UserProfile(val userId: Long)
@Serializable data object EditProfile
@Serializable data object Friends
@Serializable data class Reviews(val userId: Long)
