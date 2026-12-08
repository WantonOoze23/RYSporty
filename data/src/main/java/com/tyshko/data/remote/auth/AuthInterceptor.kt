package com.tyshko.data.remote.auth

import com.tyshko.data.local.datastore.TokenStore
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenStore: TokenStore) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        // Public auth endpoints must not carry a token: a 401 there means wrong credentials, not an expired session
        if (PUBLIC_PATHS.any { request.url.encodedPath.endsWith(it) }) {
            return chain.proceed(request)
        }
        val accessToken = tokenStore.currentTokens()?.accessToken ?: return chain.proceed(request)
        return chain.proceed(
            request.newBuilder()
                .header(AUTHORIZATION, "$BEARER$accessToken")
                .build()
        )
    }

    companion object {
        const val AUTHORIZATION = "Authorization"
        const val BEARER = "Bearer "
        private val PUBLIC_PATHS = listOf("/auth/login", "/auth/register", "/auth/refresh")
    }
}
