package com.tyshko.data.mapper

import com.tyshko.data.local.datastore.Tokens
import com.tyshko.data.remote.dto.AuthResponse
import com.tyshko.data.remote.dto.LoginRequest
import com.tyshko.data.remote.dto.RegisterRequest
import com.tyshko.domain.model.auth.AuthSession
import com.tyshko.domain.model.auth.Credentials
import com.tyshko.domain.model.auth.RegistrationData

internal fun RegistrationData.toRequest() = RegisterRequest(
    firstName = firstName,
    lastName = lastName,
    nickname = nickname,
    email = email,
    phone = phone,
    birthDate = birthDate.toString(),
    password = password
)

internal fun Credentials.toRequest() = LoginRequest(email = email, password = password)

internal fun AuthResponse.toTokens() = Tokens(accessToken = accessToken, refreshToken = refreshToken)

internal fun AuthResponse.toSession() = AuthSession(userId = user.id)
