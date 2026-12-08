package com.tyshko.domain.usecase.friend

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.friend.FriendshipState
import com.tyshko.domain.repository.FriendRepository

class RespondToFriendRequestUseCase(private val friendRepository: FriendRepository) {
    suspend operator fun invoke(requestId: Long, accept: Boolean): AppResult<FriendshipState> =
        friendRepository.respondToFriendRequest(requestId, accept)
}
