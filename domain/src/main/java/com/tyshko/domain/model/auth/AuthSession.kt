package com.tyshko.domain.model.auth

/** Tokens are a :data concern (DataStore + automatic refresh); the domain only knows who is logged in. */
data class AuthSession(
    val userId: Long
)
