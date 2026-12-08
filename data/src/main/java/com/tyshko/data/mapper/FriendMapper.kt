package com.tyshko.data.mapper

import com.tyshko.data.remote.ImageUrlResolver
import com.tyshko.data.remote.dto.FriendRequestDto
import com.tyshko.data.remote.dto.FriendRequestsResponse
import com.tyshko.data.remote.dto.FriendshipStateResponse
import com.tyshko.domain.model.friend.FriendRequest
import com.tyshko.domain.model.friend.FriendRequests
import com.tyshko.domain.model.friend.FriendshipState

internal fun FriendRequestDto.toDomain(urls: ImageUrlResolver) = FriendRequest(
    id = id,
    user = user.toDomain(urls),
    direction = direction,
    createdAt = createdAt.toInstant()
)

internal fun FriendRequestsResponse.toDomain(urls: ImageUrlResolver) = FriendRequests(
    incoming = incoming.map { it.toDomain(urls) },
    outgoing = outgoing.map { it.toDomain(urls) }
)

internal fun FriendshipStateResponse.toDomain() = FriendshipState(
    userId = userId,
    relation = relation,
    friendshipId = friendshipId
)
