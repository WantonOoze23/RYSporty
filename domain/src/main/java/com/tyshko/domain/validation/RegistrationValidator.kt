package com.tyshko.domain.validation

import com.tyshko.domain.model.auth.Credentials
import com.tyshko.domain.model.auth.RegistrationData
import java.time.Clock
import java.time.LocalDate
import com.tyshko.domain.validation.ValidationRules as R

class RegistrationValidator(private val clock: Clock = Clock.systemDefaultZone()) {

    fun validate(data: RegistrationData): ValidationResult = buildValidation {
        val firstName = data.firstName.trim()
        val lastName = data.lastName.trim()
        val nickname = data.nickname.trim()
        val email = data.email.trim()
        val phone = data.phone?.trim().orEmpty()

        check(firstName.isNotEmpty(), FormField.FIRST_NAME, ValidationReason.REQUIRED)
        check(firstName.length <= R.NAME_MAX, FormField.FIRST_NAME, ValidationReason.TOO_LONG)
        check(lastName.isNotEmpty(), FormField.LAST_NAME, ValidationReason.REQUIRED)
        check(lastName.length <= R.NAME_MAX, FormField.LAST_NAME, ValidationReason.TOO_LONG)

        check(nickname.length >= R.NICKNAME_MIN, FormField.NICKNAME, ValidationReason.TOO_SHORT)
        check(nickname.length <= R.NICKNAME_MAX, FormField.NICKNAME, ValidationReason.TOO_LONG)

        check(email.isNotEmpty(), FormField.EMAIL, ValidationReason.REQUIRED)
        check(email.length <= R.EMAIL_MAX, FormField.EMAIL, ValidationReason.TOO_LONG)
        check(R.EMAIL_REGEX.matches(email), FormField.EMAIL, ValidationReason.INVALID_FORMAT)

        check(phone.isEmpty() || R.PHONE_REGEX.matches(phone), FormField.PHONE, ValidationReason.INVALID_FORMAT)

        val today = LocalDate.now(clock)
        check(R.ageOn(data.birthDate, today) in R.USER_AGE, FormField.BIRTH_DATE, ValidationReason.OUT_OF_RANGE)
        check(data.password.length >= R.PASSWORD_MIN, FormField.PASSWORD, ValidationReason.TOO_SHORT)
    }

    fun validate(credentials: Credentials): ValidationResult = buildValidation {
        check(credentials.email.isNotBlank(), FormField.EMAIL, ValidationReason.REQUIRED)
        check(credentials.password.isNotEmpty(), FormField.PASSWORD, ValidationReason.REQUIRED)
    }
}
