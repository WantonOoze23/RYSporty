package com.tyshko.domain.model.user

import java.time.LocalDate

data class ProfileUpdate(
    val firstName: String,
    val lastName: String,
    val nickname: String,
    val phone: String?,
    val birthDate: LocalDate
)
