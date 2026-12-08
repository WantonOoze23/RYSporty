package com.tyshko.rysporty.ui.util

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.validation.ValidationReason
import com.tyshko.rysporty.R

/** Server messages are in English; known ones are shown as localized texts. */
private val knownServerMessages = listOf(
    "invalid email or password" to R.string.error_invalid_credentials,
    "email already exists" to R.string.error_email_taken,
    "nickname is already taken" to R.string.error_nickname_taken,
    "already joined" to R.string.error_already_joined,
    "no free spots" to R.string.error_no_spots,
    "already started" to R.string.error_event_started,
    "age for this event" to R.string.error_age_restriction,
    "already reported" to R.string.error_already_reported,
    "already reviewed" to R.string.error_already_reviewed,
    "already friends" to R.string.error_already_friends,
    "already been sent" to R.string.error_request_already_sent,
    "no calendar app" to R.string.error_calendar
)

@StringRes
fun DomainError.messageRes(): Int {
    val serverMessage = message?.lowercase()
    if (serverMessage != null) {
        knownServerMessages.firstOrNull { (key, _) -> key in serverMessage }?.let { return it.second }
    }
    return when (this) {
        DomainError.Network -> R.string.error_network
        DomainError.Unauthorized -> R.string.error_unauthorized
        is DomainError.Forbidden -> R.string.error_forbidden
        is DomainError.NotFound -> R.string.error_not_found
        is DomainError.Conflict -> R.string.error_conflict
        is DomainError.BadRequest -> R.string.error_bad_request
        is DomainError.Validation -> R.string.error_validation
        DomainError.LocationUnavailable -> R.string.error_location
        is DomainError.Server -> R.string.error_server
        is DomainError.Unknown -> R.string.error_unknown
    }
}

@Composable
fun DomainError.text(): String = stringResource(messageRes())

@StringRes
fun ValidationReason.messageRes(): Int = when (this) {
    ValidationReason.REQUIRED -> R.string.validation_required
    ValidationReason.TOO_SHORT -> R.string.validation_too_short
    ValidationReason.TOO_LONG -> R.string.validation_too_long
    ValidationReason.INVALID_FORMAT -> R.string.validation_invalid_format
    ValidationReason.OUT_OF_RANGE -> R.string.validation_out_of_range
    ValidationReason.MUST_BE_IN_FUTURE -> R.string.validation_in_future
    ValidationReason.TOO_FAR_IN_FUTURE -> R.string.validation_too_far
    ValidationReason.MIN_GREATER_THAN_MAX -> R.string.validation_min_max
    ValidationReason.TOO_MANY -> R.string.validation_too_many
    ValidationReason.TOO_LARGE -> R.string.validation_too_large
    ValidationReason.UNSUPPORTED_FORMAT -> R.string.validation_unsupported
}
