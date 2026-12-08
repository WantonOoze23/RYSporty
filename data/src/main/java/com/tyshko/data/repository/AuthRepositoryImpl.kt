package com.tyshko.data.repository

import com.tyshko.data.local.datastore.SessionDataStore
import com.tyshko.data.local.db.AppDatabase
import com.tyshko.data.mapper.toRequest
import com.tyshko.data.mapper.toSession
import com.tyshko.data.mapper.toTokens
import com.tyshko.data.remote.api.AuthApi
import com.tyshko.data.remote.dto.AuthResponse
import com.tyshko.data.remote.safeApiCall
import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.model.auth.AuthSession
import com.tyshko.domain.model.auth.Credentials
import com.tyshko.domain.model.auth.RegistrationData
import com.tyshko.domain.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val session: SessionDataStore,
    private val database: AppDatabase
) : AuthRepository {

    override suspend fun register(data: RegistrationData): AppResult<AuthSession> =
        startSession(safeApiCall { authApi.register(data.toRequest()) })

    override suspend fun login(credentials: Credentials): AppResult<AuthSession> {
        val result = safeApiCall { authApi.login(credentials.toRequest()) }
        // On the login screen 401 means wrong credentials, not an expired session
        if (result is AppResult.Failure && result.error == DomainError.Unauthorized) {
            return AppResult.Failure(DomainError.BadRequest("Invalid email or password"))
        }
        return startSession(result)
    }

    override suspend fun logout(): AppResult<Unit> {
        // Local data is cleared even if the server can't be reached
        safeApiCall { authApi.logout() }
        session.clear()
        withContext(Dispatchers.IO) { database.clearAllTables() }
        return AppResult.Success(Unit)
    }

    override fun observeSession(): Flow<AuthSession?> = session.session

    private suspend fun startSession(result: AppResult<AuthResponse>): AppResult<AuthSession> =
        when (result) {
            is AppResult.Success -> {
                // Another user may have been logged in before
                withContext(Dispatchers.IO) { database.clearAllTables() }
                session.saveSession(result.data.user.id, result.data.toTokens())
                AppResult.Success(result.data.toSession())
            }
            is AppResult.Failure -> AppResult.Failure(result.error)
        }
}
