package com.tyshko.domain.usecase.auth

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.repository.AuthRepository

class LogoutUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(): AppResult<Unit> = authRepository.logout()
}
