package com.tyshko.domain.usecase.user

import com.tyshko.domain.model.user.UserProfile
import com.tyshko.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow

class ObserveMyProfileUseCase(private val userRepository: UserRepository) {
    operator fun invoke(): Flow<UserProfile?> = userRepository.observeMyProfile()
}
