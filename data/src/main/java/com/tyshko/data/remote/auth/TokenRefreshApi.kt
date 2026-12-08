package com.tyshko.data.remote.auth

import com.tyshko.data.remote.dto.AuthResponse
import com.tyshko.data.remote.dto.RefreshTokenRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Blocking refresh call used by [TokenAuthenticator].
 * Must be created from an OkHttpClient without the authenticator to avoid recursion.
 */
interface TokenRefreshApi {
    @POST("auth/refresh")
    fun refresh(@Body body: RefreshTokenRequest): Call<AuthResponse>
}
