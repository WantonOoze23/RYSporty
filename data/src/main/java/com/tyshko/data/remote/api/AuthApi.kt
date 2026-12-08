package com.tyshko.data.remote.api

import com.tyshko.data.remote.dto.AuthResponse
import com.tyshko.data.remote.dto.LoginRequest
import com.tyshko.data.remote.dto.MessageResponse
import com.tyshko.data.remote.dto.RegisterRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("auth/logout")
    suspend fun logout(): MessageResponse
}
