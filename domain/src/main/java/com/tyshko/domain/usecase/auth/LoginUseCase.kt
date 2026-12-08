package com.tyshko.domain.usecase.auth

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.auth.AuthSession
import com.tyshko.domain.model.auth.Credentials
import com.tyshko.domain.repository.AuthRepository
import com.tyshko.domain.validation.RegistrationValidator
import com.tyshko.domain.validation.ifValid

class LoginUseCase(
    private val authRepository: AuthRepository,
    private val validator: RegistrationValidator
) {
    suspend operator fun invoke(credentials: Credentials): AppResult<AuthSession> {
        val normalized = credentials.copy(email = credentials.email.trim().lowercase())
        return validator.validate(normalized).ifValid { authRepository.login(normalized) }
    }
}
