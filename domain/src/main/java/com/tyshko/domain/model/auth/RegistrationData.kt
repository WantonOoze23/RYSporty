package com.tyshko.domain.model.auth

import java.time.LocalDate

data class RegistrationData(
    val firstName: String,
    val lastName: String,
    val nickname: String,
    val email: String,
    val phone: String?,
    val birthDate: LocalDate,
    val password: String
)
