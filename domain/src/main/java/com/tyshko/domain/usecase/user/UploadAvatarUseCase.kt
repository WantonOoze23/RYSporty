package com.tyshko.domain.usecase.user

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.common.ImageFile
import com.tyshko.domain.model.user.UserProfile
import com.tyshko.domain.repository.UserRepository
import com.tyshko.domain.validation.ProfileValidator
import com.tyshko.domain.validation.ifValid

class UploadAvatarUseCase(
    private val userRepository: UserRepository,
    private val validator: ProfileValidator
) {
    suspend operator fun invoke(image: ImageFile): AppResult<UserProfile> =
        validator.validateImage(image).ifValid { userRepository.uploadAvatar(image) }
}
