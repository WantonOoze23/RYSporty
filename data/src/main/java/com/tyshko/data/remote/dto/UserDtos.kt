package com.tyshko.data.remote.dto

import com.tyshko.domain.model.enums.RelationStatus
import kotlinx.serialization.Serializable

@Serializable
data class PublicUserDto(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val nickname: String,
    val avatarUrl: String? = null
)

@Serializable
data class UserProfileDto(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val nickname: String,
    val age: Int,
    val birthDate: String? = null,
    val avatarUrl: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val createdAt: String,
    val createdEventsCount: Int,
    val participatedEventsCount: Int,
    val friendsCount: Int,
    val averageRating: Double? = null,
    val reviewsCount: Int,
    val relation: RelationStatus,
    val friendshipId: Long? = null
)

@Serializable
data class UpdateProfileRequest(
    val firstName: String,
    val lastName: String,
    val nickname: String,
    val phone: String? = null,
    val birthDate: String
)
