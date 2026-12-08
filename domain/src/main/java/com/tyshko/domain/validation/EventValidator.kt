package com.tyshko.domain.validation

import com.tyshko.domain.model.common.ImageFile
import com.tyshko.domain.model.event.EventDraft
import com.tyshko.domain.model.event.EventReport
import com.tyshko.domain.model.review.ReviewDraft
import java.time.Clock
import java.time.temporal.ChronoUnit
import com.tyshko.domain.validation.ValidationRules as R

/** [clock] is injectable so tests can fix the current time. */
class EventValidator(
    private val clock: Clock = Clock.systemUTC(),
    private val profileValidator: ProfileValidator = ProfileValidator()
) {

    fun validate(draft: EventDraft): ValidationResult = buildValidation {
        val now = clock.instant()
        val title = draft.title.trim()
        val description = draft.description.trim()
        val address = draft.address?.trim().orEmpty()

        check(title.isNotEmpty(), FormField.TITLE, ValidationReason.REQUIRED)
        check(title.length >= R.TITLE_MIN, FormField.TITLE, ValidationReason.TOO_SHORT)
        check(title.length <= R.TITLE_MAX, FormField.TITLE, ValidationReason.TOO_LONG)

        check(description.isNotEmpty(), FormField.DESCRIPTION, ValidationReason.REQUIRED)
        check(description.length <= R.DESCRIPTION_MAX, FormField.DESCRIPTION, ValidationReason.TOO_LONG)

        check(draft.startTime.isAfter(now), FormField.START_TIME, ValidationReason.MUST_BE_IN_FUTURE)
        check(
            !draft.startTime.isAfter(now.plus(R.MAX_DAYS_AHEAD, ChronoUnit.DAYS)),
            FormField.START_TIME,
            ValidationReason.TOO_FAR_IN_FUTURE
        )

        check(draft.durationMinutes in R.DURATION_MINUTES, FormField.DURATION, ValidationReason.OUT_OF_RANGE)
        check(draft.location.isValid, FormField.LOCATION, ValidationReason.INVALID_FORMAT)
        check(address.length <= R.ADDRESS_MAX, FormField.ADDRESS, ValidationReason.TOO_LONG)

        val minAge = draft.minAge
        val maxAge = draft.maxAge
        check(minAge == null || minAge in R.EVENT_AGE, FormField.MIN_AGE, ValidationReason.OUT_OF_RANGE)
        check(maxAge == null || maxAge in R.EVENT_AGE, FormField.MAX_AGE, ValidationReason.OUT_OF_RANGE)
        check(
            minAge == null || maxAge == null || minAge <= maxAge,
            FormField.MAX_AGE,
            ValidationReason.MIN_GREATER_THAN_MAX
        )

        val maxParticipants = draft.maxParticipants
        check(
            maxParticipants == null || maxParticipants in R.MAX_PARTICIPANTS,
            FormField.MAX_PARTICIPANTS,
            ValidationReason.OUT_OF_RANGE
        )
    }

    /** [existingCount] is the number of photos the event already has. */
    fun validatePhotos(photos: List<ImageFile>, existingCount: Int = 0): ValidationResult {
        val countResult = buildValidation {
            check(photos.isNotEmpty(), FormField.PHOTOS, ValidationReason.REQUIRED)
            check(existingCount + photos.size <= R.MAX_PHOTOS_PER_EVENT, FormField.PHOTOS, ValidationReason.TOO_MANY)
        }
        val firstInvalid = photos.asSequence()
            .map { profileValidator.validateImage(it, FormField.PHOTOS) }
            .firstOrNull { !it.isValid }
        return if (firstInvalid != null && countResult.isValid) firstInvalid else countResult
    }

    fun validateComment(content: String): ValidationResult = buildValidation {
        val text = content.trim()
        check(text.isNotEmpty(), FormField.COMMENT, ValidationReason.REQUIRED)
        check(text.length <= R.COMMENT_MAX, FormField.COMMENT, ValidationReason.TOO_LONG)
    }

    fun validateReview(draft: ReviewDraft): ValidationResult = buildValidation {
        check(draft.rating in R.RATING, FormField.RATING, ValidationReason.OUT_OF_RANGE)
        check(
            (draft.comment?.trim()?.length ?: 0) <= R.REVIEW_COMMENT_MAX,
            FormField.COMMENT,
            ValidationReason.TOO_LONG
        )
    }

    fun validateReport(report: EventReport): ValidationResult = buildValidation {
        check(
            (report.details?.trim()?.length ?: 0) <= R.REPORT_DETAILS_MAX,
            FormField.REPORT_DETAILS,
            ValidationReason.TOO_LONG
        )
    }
}
