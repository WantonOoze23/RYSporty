package com.tyshko.domain.usecase.user

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.user.UserProfile
import com.tyshko.domain.repository.UserRepository

class GetUserProfileUseCase(private val userRepository: UserRepository) {
    suspend operator fun invoke(userId: Long): AppResult<UserProfile> = userRepository.getProfile(userId)
}
