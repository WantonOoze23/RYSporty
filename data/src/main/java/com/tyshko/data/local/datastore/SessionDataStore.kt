package com.tyshko.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.tyshko.domain.model.auth.AuthSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import java.io.IOException

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

class SessionDataStore(context: Context) : TokenStore {

    private val dataStore = context.applicationContext.sessionDataStore

    // In-memory copy so interceptors don't hit the disk on every request
    @Volatile private var cachedTokens: Tokens? = null
    @Volatile private var isLoaded = false

    val session: Flow<AuthSession?> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            val userId = prefs[USER_ID]
            if (userId != null && prefs[ACCESS_TOKEN] != null) AuthSession(userId) else null
        }

    suspend fun saveSession(userId: Long, tokens: Tokens) {
        dataStore.edit { prefs ->
            prefs[USER_ID] = userId
            prefs[ACCESS_TOKEN] = tokens.accessToken
            prefs[REFRESH_TOKEN] = tokens.refreshToken
        }
        remember(tokens)
    }

    suspend fun updateTokens(tokens: Tokens) {
        dataStore.edit { prefs ->
            prefs[ACCESS_TOKEN] = tokens.accessToken
            prefs[REFRESH_TOKEN] = tokens.refreshToken
        }
        remember(tokens)
    }

    suspend fun clear() {
        dataStore.edit { it.clear() }
        remember(null)
    }

    suspend fun readTokens(): Tokens? {
        val prefs = dataStore.data.first()
        val access = prefs[ACCESS_TOKEN] ?: return null
        val refresh = prefs[REFRESH_TOKEN] ?: return null
        return Tokens(access, refresh)
    }

    override fun currentTokens(): Tokens? {
        if (!isLoaded) {
            remember(runBlocking { readTokens() })
        }
        return cachedTokens
    }

    override fun updateTokensBlocking(tokens: Tokens) = runBlocking { updateTokens(tokens) }

    override fun clearBlocking() = runBlocking { clear() }

    private fun remember(tokens: Tokens?) {
        cachedTokens = tokens
        isLoaded = true
    }

    private companion object {
        val USER_ID = longPreferencesKey("user_id")
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
    }
}
