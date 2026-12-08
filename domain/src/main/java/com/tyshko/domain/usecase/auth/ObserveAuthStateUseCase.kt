package com.tyshko.domain.usecase.auth

import com.tyshko.domain.model.auth.AuthSession
import com.tyshko.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged

/** Emits null when logged out, including after :data drops the session on a failed refresh. */
class ObserveAuthStateUseCase(private val authRepository: AuthRepository) {
    operator fun invoke(): Flow<AuthSession?> = authRepository.observeSession().distinctUntilChanged()
}
