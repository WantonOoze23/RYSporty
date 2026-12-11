package com.tyshko.domain.validation

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError

/** Form field the error belongs to, so the UI can highlight it. */
enum class FormField {
    FIRST_NAME,
    LAST_NAME,
    NICKNAME,
    EMAIL,
    PHONE,
    BIRTH_DATE,
    PASSWORD,
    TITLE,
    DESCRIPTION,
    START_TIME,
    DURATION,
    LOCATION,
    ADDRESS,
    MIN_AGE,
    MAX_AGE,
    MAX_PARTICIPANTS,
    PHOTOS,
    IMAGE,
    COMMENT,
    RATING,
    REPORT_DETAILS
}

/** The UI maps the reason to a localized message. */
enum class ValidationReason {
    REQUIRED,
    TOO_SHORT,
    TOO_LONG,
    INVALID_FORMAT,
    OUT_OF_RANGE,
    MUST_BE_IN_FUTURE,
    TOO_FAR_IN_FUTURE,
    MIN_GREATER_THAN_MAX,
    TOO_MANY,
    TOO_LARGE,
    UNSUPPORTED_FORMAT
}

data class ValidationError(
    val field: FormField,
    val reason: ValidationReason
)

data class ValidationResult(val errors: List<ValidationError>) {
    val isValid: Boolean get() = errors.isEmpty()

    fun errorFor(field: FormField): ValidationReason? = errors.firstOrNull { it.field == field }?.reason

    operator fun plus(other: ValidationResult) = ValidationResult(errors + other.errors)

    companion object {
        val Valid = ValidationResult(emptyList())
    }
}

/** DSL: buildValidation { check(title.length >= 3, FormField.TITLE, ValidationReason.TOO_SHORT) } */
class ValidationBuilder {
    private val errors = mutableListOf<ValidationError>()

    /** Adds an error if [condition] is false; at most one error per field. */
    fun check(condition: Boolean, field: FormField, reason: ValidationReason) {
        if (!condition && errors.none { it.field == field }) {
            errors += ValidationError(field, reason)
        }
    }

    fun build() = ValidationResult(errors.toList())
}

inline fun buildValidation(block: ValidationBuilder.() -> Unit): ValidationResult =
    ValidationBuilder().apply(block).build()

/** Runs [action] only if valid, otherwise returns DomainError.Validation. */
inline fun <T> ValidationResult.ifValid(action: () -> AppResult<T>): AppResult<T> =
    if (isValid) action() else AppResult.Failure(DomainError.Validation(errors))
