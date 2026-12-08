package com.tyshko.domain.usecase.friend

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.user.UserShort
import com.tyshko.domain.repository.FriendRepository

class GetFriendsUseCase(private val friendRepository: FriendRepository) {
    suspend operator fun invoke(): AppResult<List<UserShort>> = friendRepository.getFriends()
}
