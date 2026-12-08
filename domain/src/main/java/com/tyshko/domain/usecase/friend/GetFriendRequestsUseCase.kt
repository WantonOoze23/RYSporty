package com.tyshko.domain.usecase.friend

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.friend.FriendRequests
import com.tyshko.domain.repository.FriendRepository

class GetFriendRequestsUseCase(private val friendRepository: FriendRepository) {
    suspend operator fun invoke(): AppResult<FriendRequests> = friendRepository.getFriendRequests()
}
