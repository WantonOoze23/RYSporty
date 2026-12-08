package com.tyshko.domain.repository

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.friend.FriendRequests
import com.tyshko.domain.model.friend.FriendshipState
import com.tyshko.domain.model.user.UserShort

interface FriendRepository {
    suspend fun getFriends(): AppResult<List<UserShort>>
    suspend fun getFriendRequests(): AppResult<FriendRequests>
    suspend fun sendFriendRequest(userId: Long): AppResult<FriendshipState>
    suspend fun respondToFriendRequest(requestId: Long, accept: Boolean): AppResult<FriendshipState>

    /** Unfriends or cancels an outgoing request. */
    suspend fun removeFriend(userId: Long): AppResult<FriendshipState>
}
