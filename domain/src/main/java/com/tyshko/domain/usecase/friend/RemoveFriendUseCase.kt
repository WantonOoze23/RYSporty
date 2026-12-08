package com.tyshko.domain.usecase.friend

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.friend.FriendshipState
import com.tyshko.domain.repository.FriendRepository

/** Unfriends or cancels an outgoing request. */
class RemoveFriendUseCase(private val friendRepository: FriendRepository) {
    suspend operator fun invoke(userId: Long): AppResult<FriendshipState> = friendRepository.removeFriend(userId)
}
