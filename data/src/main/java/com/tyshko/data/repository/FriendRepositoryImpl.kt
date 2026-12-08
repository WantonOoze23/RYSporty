package com.tyshko.data.repository

import com.tyshko.data.mapper.toDomain
import com.tyshko.data.remote.ImageUrlResolver
import com.tyshko.data.remote.api.FriendApi
import com.tyshko.data.remote.dto.RespondFriendRequest
import com.tyshko.data.remote.safeApiCall
import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.friend.FriendRequests
import com.tyshko.domain.model.friend.FriendshipState
import com.tyshko.domain.model.user.UserShort
import com.tyshko.domain.repository.FriendRepository

class FriendRepositoryImpl(
    private val friendApi: FriendApi,
    private val urls: ImageUrlResolver
) : FriendRepository {

    override suspend fun getFriends(): AppResult<List<UserShort>> =
        safeApiCall { friendApi.getFriends().map { it.toDomain(urls) } }

    override suspend fun getFriendRequests(): AppResult<FriendRequests> =
        safeApiCall { friendApi.getRequests().toDomain(urls) }

    override suspend fun sendFriendRequest(userId: Long): AppResult<FriendshipState> =
        safeApiCall { friendApi.sendRequest(userId).toDomain() }

    override suspend fun respondToFriendRequest(requestId: Long, accept: Boolean): AppResult<FriendshipState> =
        safeApiCall { friendApi.respond(requestId, RespondFriendRequest(accept)).toDomain() }

    override suspend fun removeFriend(userId: Long): AppResult<FriendshipState> =
        safeApiCall { friendApi.remove(userId).toDomain() }
}
