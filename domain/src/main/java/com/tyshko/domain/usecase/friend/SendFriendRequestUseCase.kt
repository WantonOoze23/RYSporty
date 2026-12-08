package com.tyshko.domain.usecase.friend

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.friend.FriendshipState
import com.tyshko.domain.repository.FriendRepository

/** If the other user has already sent a request, the server makes you friends right away. */
class SendFriendRequestUseCase(private val friendRepository: FriendRepository) {
    suspend operator fun invoke(userId: Long): AppResult<FriendshipState> = friendRepository.sendFriendRequest(userId)
}
