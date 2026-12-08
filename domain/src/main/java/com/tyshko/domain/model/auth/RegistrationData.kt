package com.tyshko.domain.model.auth

data class RegistrationData(
    val firstName: String,
    val lastName: String,
    val nickname: String,
    val email: String,
    val phone: String?,
    val age: Int,
    val password: String
)
