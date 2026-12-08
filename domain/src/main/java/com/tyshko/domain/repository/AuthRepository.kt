package com.tyshko.domain.repository

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.auth.AuthSession
import com.tyshko.domain.model.auth.Credentials
import com.tyshko.domain.model.auth.RegistrationData
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    /** On success the tokens are stored and the user is logged in. */
    suspend fun register(data: RegistrationData): AppResult<AuthSession>

    suspend fun login(credentials: Credentials): AppResult<AuthSession>

    /** Revokes tokens on the server and always clears local data, even offline. */
    suspend fun logout(): AppResult<Unit>

    /** Null when the user is logged out or the session has expired. */
    fun observeSession(): Flow<AuthSession?>
}
