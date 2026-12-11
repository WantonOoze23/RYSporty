package com.tyshko.domain.validation

import com.tyshko.domain.model.common.ImageFile
import com.tyshko.domain.model.user.ProfileUpdate
import java.time.Clock
import java.time.LocalDate
import com.tyshko.domain.validation.ValidationRules as R

class ProfileValidator(private val clock: Clock = Clock.systemDefaultZone()) {

    fun validate(update: ProfileUpdate): ValidationResult = buildValidation {
        val firstName = update.firstName.trim()
        val lastName = update.lastName.trim()
        val nickname = update.nickname.trim()
        val phone = update.phone?.trim().orEmpty()

        check(firstName.isNotEmpty(), FormField.FIRST_NAME, ValidationReason.REQUIRED)
        check(firstName.length <= R.NAME_MAX, FormField.FIRST_NAME, ValidationReason.TOO_LONG)
        check(lastName.isNotEmpty(), FormField.LAST_NAME, ValidationReason.REQUIRED)
        check(lastName.length <= R.NAME_MAX, FormField.LAST_NAME, ValidationReason.TOO_LONG)
        check(nickname.length >= R.NICKNAME_MIN, FormField.NICKNAME, ValidationReason.TOO_SHORT)
        check(nickname.length <= R.NICKNAME_MAX, FormField.NICKNAME, ValidationReason.TOO_LONG)
        check(phone.isEmpty() || R.PHONE_REGEX.matches(phone), FormField.PHONE, ValidationReason.INVALID_FORMAT)
        val today = LocalDate.now(clock)
        check(R.ageOn(update.birthDate, today) in R.USER_AGE, FormField.BIRTH_DATE, ValidationReason.OUT_OF_RANGE)
    }

    fun validateImage(image: ImageFile, field: FormField = FormField.IMAGE): ValidationResult = buildValidation {
        check(image.sizeBytes > 0, field, ValidationReason.REQUIRED)
        check(image.sizeBytes <= R.IMAGE_MAX_BYTES, field, ValidationReason.TOO_LARGE)
        check(image.mimeType.lowercase() in R.IMAGE_MIME_TYPES, field, ValidationReason.UNSUPPORTED_FORMAT)
    }
}
