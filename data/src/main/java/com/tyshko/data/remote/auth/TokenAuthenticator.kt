package com.tyshko.data.remote.auth

import com.tyshko.data.local.datastore.TokenStore
import com.tyshko.data.local.datastore.Tokens
import com.tyshko.data.remote.dto.RefreshTokenRequest
import com.tyshko.data.remote.auth.AuthInterceptor.Companion.AUTHORIZATION
import com.tyshko.data.remote.auth.AuthInterceptor.Companion.BEARER
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

/**
 * Called by OkHttp on 401: refreshes the token pair once and retries the request.
 * If the refresh token is rejected, the session is cleared so the app returns to login.
 */
class TokenAuthenticator(
    private val tokenStore: TokenStore,
    private val refreshApi: TokenRefreshApi
) : Authenticator {

    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        val failedToken = response.request.header(AUTHORIZATION)?.removePrefix(BEARER) ?: return null
        if (response.retryCount() >= MAX_RETRIES) return null

        // Parallel requests that got 401 wait here; only the first one actually refreshes
        synchronized(lock) {
            val current = tokenStore.currentTokens() ?: return null
            if (current.accessToken != failedToken) {
                return response.request.withToken(current.accessToken)
            }

            val refreshResponse = try {
                refreshApi.refresh(RefreshTokenRequest(current.refreshToken)).execute()
            } catch (e: IOException) {
                return null
            }

            val body = refreshResponse.body()
            if (refreshResponse.isSuccessful && body != null) {
                tokenStore.updateTokensBlocking(Tokens(body.accessToken, body.refreshToken))
                return response.request.withToken(body.accessToken)
            }
            if (refreshResponse.code() == 401) {
                tokenStore.clearBlocking()
            }
            return null
        }
    }

    private fun Request.withToken(accessToken: String): Request =
        newBuilder().header(AUTHORIZATION, "$BEARER$accessToken").build()

    private fun Response.retryCount(): Int {
        var count = 0
        var prior = priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }

    private companion object {
        const val MAX_RETRIES = 2
    }
}
