package com.tyshko.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val firstName: String,
    val lastName: String,
    val nickname: String,
    val email: String,
    val phone: String? = null,
    /** ISO date, e.g. 2003-05-17. */
    val birthDate: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RefreshTokenRequest(
    val refreshToken: String
)

@Serializable
data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val user: UserSummaryDto
)

@Serializable
data class UserSummaryDto(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val nickname: String,
    val email: String,
    val phone: String? = null,
    val age: Int,
    val avatarUrl: String? = null,
    val birthDate: String? = null
)
