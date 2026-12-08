package com.tyshko.domain.usecase.user

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.user.ProfileUpdate
import com.tyshko.domain.model.user.UserProfile
import com.tyshko.domain.repository.UserRepository
import com.tyshko.domain.validation.ProfileValidator
import com.tyshko.domain.validation.ifValid

class UpdateProfileUseCase(
    private val userRepository: UserRepository,
    private val validator: ProfileValidator
) {
    suspend operator fun invoke(update: ProfileUpdate): AppResult<UserProfile> {
        val normalized = update.copy(
            firstName = update.firstName.trim(),
            lastName = update.lastName.trim(),
            nickname = update.nickname.trim(),
            phone = update.phone?.trim()?.takeIf { it.isNotEmpty() }
        )
        return validator.validate(normalized).ifValid { userRepository.updateProfile(normalized) }
    }
}
