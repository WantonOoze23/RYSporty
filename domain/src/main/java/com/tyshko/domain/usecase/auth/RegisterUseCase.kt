package com.tyshko.domain.usecase.auth

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.auth.AuthSession
import com.tyshko.domain.model.auth.RegistrationData
import com.tyshko.domain.repository.AuthRepository
import com.tyshko.domain.validation.RegistrationValidator
import com.tyshko.domain.validation.ifValid

class RegisterUseCase(
    private val authRepository: AuthRepository,
    private val validator: RegistrationValidator
) {
    suspend operator fun invoke(data: RegistrationData): AppResult<AuthSession> {
        val normalized = data.copy(
            firstName = data.firstName.trim(),
            lastName = data.lastName.trim(),
            nickname = data.nickname.trim(),
            email = data.email.trim().lowercase(),
            phone = data.phone?.trim()?.takeIf { it.isNotEmpty() }
        )
        return validator.validate(normalized).ifValid { authRepository.register(normalized) }
    }
}
