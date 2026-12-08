package com.tyshko.data.remote.dto

import com.tyshko.domain.model.enums.FriendRequestDirection
import com.tyshko.domain.model.enums.RelationStatus
import kotlinx.serialization.Serializable

@Serializable
data class FriendRequestDto(
    val id: Long,
    val user: PublicUserDto,
    val direction: FriendRequestDirection,
    val createdAt: String
)

@Serializable
data class FriendRequestsResponse(
    val incoming: List<FriendRequestDto>,
    val outgoing: List<FriendRequestDto>
)

@Serializable
data class RespondFriendRequest(
    val accept: Boolean
)

@Serializable
data class FriendshipStateResponse(
    val userId: Long,
    val relation: RelationStatus,
    val friendshipId: Long? = null
)

@Serializable
data class CreateReviewRequest(
    val rating: Int,
    val comment: String? = null
)

@Serializable
data class ReviewDto(
    val id: Long,
    val eventId: Long,
    val eventTitle: String? = null,
    val rating: Int,
    val comment: String? = null,
    val createdAt: String,
    val reviewer: PublicUserDto? = null
)

@Serializable
data class ReviewsResponse(
    val averageRating: Double? = null,
    val count: Int,
    val items: List<ReviewDto>
)
